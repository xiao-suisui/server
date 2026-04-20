<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import {
  confirmApply, createDevice, deleteDevice, getApplyImagePreviewUrl,
  getApplyRecords, getDevices, importDeviceExcel, previewApply,
  updateApplyRecord, updateDevice,
} from '../api/api.js'

// 常量配置
const DIFY_CONFIG = {
  UPLOAD_URL: 'http://10.27.3.135:80/v1/files/upload',
  WORKFLOW_URL: 'http://10.27.3.135:80/v1/workflows/run',
  API_KEY: 'app-UllEt11z92Pkj5WkPU6e51lu'
}

// 响应式状态
const activeTab = ref('device')
const loading = ref(false)
const message = ref('')
const messageType = ref('')

// 设备管理状态
const deviceFilter = reactive({ keyword: '', status: '', page: 1, size: 10 })
const devicePage = reactive({ records: [], total: 0, page: 1, size: 10 })
const editingId = ref(null)
const deviceForm = reactive({ deviceName: '', snCode: '', paramsText: '', status: 0, location: '' })
const paramsDialogVisible = ref(false)
const currentParams = ref([])
const deviceDialogVisible = ref(false)

// 申请管理状态
const applyForm = reactive({
  unitName: '', contactPerson: '', contactPhone: '', reason: '',
  preLocation: '', postLocation: '', deviceName: '', quantity: '',
  configParamsText: '', serialNumbersText: '',
  assetOwnerSign: '', applyUnitOwnerSign: '', receiverSign: '',
  applyImageBase64: '', applyImageContentType: '', applyImageName: '',
})
const applyImageUploading = ref(false)
const applyImageUploadResult = ref('')
const applySubmitting = ref(false)
const applyPreview = ref(null)
const applyImagePreviewUrl = ref('')
const applyPreviewRef = ref(null)
const previewErrorState = ref(false)

const applyFilter = reactive({ keyword: '', page: 1, size: 8 })
const applyPage = reactive({ records: [], total: 0, page: 1, size: 8 })
const applyDialogVisible = ref(false)
const editingApplyId = ref(null)
const applyImportDialogVisible = ref(false)
const applyEditForm = reactive({ ...applyForm })

// 计算属性
const totalPages = computed(() => Math.max(1, Math.ceil((devicePage.total || 0) / deviceFilter.size)))
const inStockCount = computed(() => devicePage.records.filter(x => x.status === 0).length)
const usedCount = computed(() => devicePage.records.filter(x => x.status === 1).length)
const applyTotalPages = computed(() => Math.max(1, Math.ceil((applyPage.total || 0) / applyFilter.size)))

// 通用工具函数
function showMessage(text, type = 'success') {
  message.value = text
  messageType.value = type
}

function parseLines(text) {
  return text.split(/\r?\n|;/).map(v => v.trim()).filter(v => v)
}

function fileToDataURL(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.readAsDataURL(file)
    reader.onload = () => resolve(reader.result)
    reader.onerror = reject
  })
}

function buildPayloadFromForm(form) {
  return {
    unitName: form.unitName, contactPerson: form.contactPerson, contactPhone: form.contactPhone,
    reason: form.reason, preLocation: form.preLocation, postLocation: form.postLocation,
    deviceName: form.deviceName, quantity: form.quantity ? Number(form.quantity) : null,
    configParams: parseLines(form.configParamsText), serialNumbers: parseLines(form.serialNumbersText),
    assetOwnerSign: form.assetOwnerSign, applyUnitOwnerSign: form.applyUnitOwnerSign, receiverSign: form.receiverSign,
    applyImageBase64: form.applyImageBase64, applyImageContentType: form.applyImageContentType, applyImageName: form.applyImageName,
  }
}

// 设备管理函数
function switchTab(tab) {
  activeTab.value = tab
  if (tab === 'apply') loadApplyRecords()
}

async function loadDevices() {
  loading.value = true
  try {
    const data = await getDevices(deviceFilter)
    Object.assign(devicePage, data)
    deviceFilter.page = data.page
  } catch (error) {
    showMessage(error.message, 'error')
  } finally {
    loading.value = false
  }
}

function goPage(page) {
  if (page < 1 || page > totalPages.value) return
  deviceFilter.page = page
  loadDevices()
}

function openParamsDialog(row) {
  currentParams.value = row.params || []
  paramsDialogVisible.value = true
}

function resetDeviceForm() {
  editingId.value = null
  Object.assign(deviceForm, { deviceName: '', snCode: '', paramsText: '', status: 0, location: '' })
}

async function submitDevice() {
  const payload = {
    deviceName: deviceForm.deviceName, snCode: deviceForm.snCode,
    params: parseLines(deviceForm.paramsText), status: Number(deviceForm.status), location: deviceForm.location,
  }
  try {
    editingId.value ? await updateDevice(editingId.value, payload) : await createDevice(payload)
    showMessage(`设备${editingId.value ? '更新' : '新增'}成功`)
    deviceDialogVisible.value = false
    resetDeviceForm()
    await loadDevices()
  } catch (error) {
    showMessage(error.message, 'error')
  }
}

function fillForEdit(row) {
  editingId.value = row.deviceId
  Object.assign(deviceForm, {
    deviceName: row.deviceName, snCode: row.snCode,
    paramsText: (row.params || []).join('\n'), status: row.status, location: row.location || ''
  })
  deviceDialogVisible.value = true
}

async function removeDevice(id) {
  if (!window.confirm('确认删除该设备吗？')) return
  try {
    await deleteDevice(id)
    showMessage('设备删除成功')
    await loadDevices()
  } catch (error) {
    showMessage(error.message, 'error')
  }
}

async function handleExcelImport(event) {
  const file = event.target.files?.[0]
  if (!file) return
  try {
    const data = await importDeviceExcel(file)
    showMessage(`导入完成：${data.successRows}/${data.totalRows}`)
    await loadDevices()
  } catch (error) {
    showMessage(error.message, 'error')
  } finally {
    event.target.value = ''
  }
}

// OCR识别函数（精简版）
async function uploadFileToDify(file) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('user', 'device-management')

  const response = await fetch(DIFY_CONFIG.UPLOAD_URL, {
    method: 'POST',
    headers: { 'Authorization': `Bearer ${DIFY_CONFIG.API_KEY}` },
    body: formData
  })

  if (!response.ok) throw new Error(`文件上传失败: ${response.status}`)
  const result = await response.json()
  return result.id
}

async function runOCRWorkflow(uploadFileId, fileType) {
  const response = await fetch(DIFY_CONFIG.WORKFLOW_URL, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${DIFY_CONFIG.API_KEY}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      inputs: {
        file: {
          transfer_method: 'local_file',
          upload_file_id: uploadFileId,
          type: fileType.startsWith('image/') ? 'image' : 'document'
        }
      },
      response_mode: 'blocking',
      user: 'device-management'
    })
  })

  if (!response.ok) throw new Error(`Workflow调用失败: ${response.status}`)
  return response.json()
}

function parseOCRResult(result) {
  const outputs = result.data?.outputs || result.outputs || {}
  const allText = (outputs.text || '') + (outputs.text2 || '')

  if (!allText) return null

  // 提取JSON
  const cleanedText = allText.replace(/```json\s*/gi, '').replace(/```\s*/g, '')
  const jsonMatches = cleanedText.match(/\{[\s\S]*?\}/g) || []

  const parsedData = {}
  for (const jsonStr of jsonMatches) {
    try {
      const data = JSON.parse(jsonStr)
      for (const [key, value] of Object.entries(data)) {
        if (value && value !== '') parsedData[key] = value
      }
    } catch (e) { }
  }

  // 字段映射
  const fieldMap = {
    '领用单位名称': 'unitName', '领用单位': 'unitName',
    '领用联系人': 'contactPerson', '联系人': 'contactPerson',
    '联系方式': 'contactPhone', '联系电话': 'contactPhone',
    '领用事由': 'reason', '领用原因': 'reason',
    '领用前位置': 'preLocation', '领用后位置': 'postLocation',
    '设备名称': 'deviceName', '数量': 'quantity',
    '设备配置参数': 'configParams', '配置参数': 'configParams',
    '设备序列号': 'serialNumbers', '序列号': 'serialNumbers'
  }

  const standardFields = {
    unitName: '', contactPerson: '', contactPhone: '', reason: '',
    preLocation: '', postLocation: '', deviceName: '', quantity: '',
    configParams: [], serialNumbers: []
  }

  for (const [ocrKey, fieldKey] of Object.entries(fieldMap)) {
    if (parsedData[ocrKey] && parsedData[ocrKey] !== '') {
      standardFields[fieldKey] = String(parsedData[ocrKey]).trim()
    }
  }

  // 处理数组字段
  if (standardFields.configParams) {
    standardFields.configParams = [standardFields.configParams]
  }
  if (standardFields.serialNumbers) {
    standardFields.serialNumbers = standardFields.serialNumbers.split(/[,，\s]+/).filter(s => s.trim())
  }

  return standardFields
}

function fillApplyForm(fields) {
  if (!fields) return

  const fieldAssignments = {
    unitName: v => applyForm.unitName = v,
    contactPerson: v => applyForm.contactPerson = v,
    contactPhone: v => applyForm.contactPhone = v,
    reason: v => applyForm.reason = v,
    preLocation: v => applyForm.preLocation = v,
    postLocation: v => applyForm.postLocation = v,
    deviceName: v => applyForm.deviceName = v,
    quantity: v => applyForm.quantity = String(v),
    configParams: v => { if (v.length) applyForm.configParamsText = v.join('\n') },
    serialNumbers: v => { if (v.length) applyForm.serialNumbersText = v.join('\n') }
  }

  for (const [key, value] of Object.entries(fields)) {
    if (value && fieldAssignments[key]) fieldAssignments[key](value)
  }
}

async function handleApplyImageUpload(event) {
  const file = event.target.files?.[0]
  if (!file) return

  applyImagePreviewUrl.value = URL.createObjectURL(file)
  applyImageUploading.value = true
  applyImageUploadResult.value = '正在上传图片...'

  try {
    applyForm.applyImageBase64 = await fileToDataURL(file)
    applyForm.applyImageContentType = file.type
    applyForm.applyImageName = file.name

    applyImageUploadResult.value = '正在上传到服务器...'
    const uploadFileId = await uploadFileToDify(file)

    applyImageUploadResult.value = '正在进行OCR识别...'
    const workflowResult = await runOCRWorkflow(uploadFileId, file.type)
    const parsedFields = parseOCRResult(workflowResult)

    if (parsedFields) {
      fillApplyForm(parsedFields)
      applyPreview.value = { parsedFields }

      const filledCount = Object.values(parsedFields).filter(v =>
        Array.isArray(v) ? v.length > 0 : (v && String(v).trim())
      ).length

      if (filledCount > 0) {
        applyImageUploadResult.value = `✓ 识别成功！自动填充了 ${filledCount} 个字段`
        showMessage(`OCR识别成功，已自动回填 ${filledCount} 个字段`, 'success')
      } else {
        applyImageUploadResult.value = '⚠ 未识别到有效字段'
        showMessage('未识别到有效字段，请手动填写', 'error')
      }
    }
  } catch (error) {
    console.error('图片处理错误:', error)
    applyImageUploadResult.value = `✗ 处理失败: ${error.message}`
    showMessage(`图片处理失败: ${error.message}`, 'error')
  } finally {
    applyImageUploading.value = false
    event.target.value = ''
  }
}

// 申请记录函数
async function loadApplyRecords() {
  loading.value = true
  try {
    const data = await getApplyRecords(applyFilter)
    Object.assign(applyPage, { records: data.records || [], total: data.total || 0, page: data.page || 1, size: data.size || applyFilter.size })
    applyFilter.page = applyPage.page
  } catch (error) {
    showMessage(error.message, 'error')
  } finally {
    loading.value = false
  }
}

function goApplyPage(page) {
  if (page < 1 || page > applyTotalPages.value) return
  applyFilter.page = page
  loadApplyRecords()
}

function openApplyImportDialog() {
  Object.assign(applyForm, {
    unitName: '', contactPerson: '', contactPhone: '', reason: '',
    preLocation: '', postLocation: '', deviceName: '', quantity: '',
    configParamsText: '', serialNumbersText: '',
    assetOwnerSign: '', applyUnitOwnerSign: '', receiverSign: '',
    applyImageBase64: '', applyImageContentType: '', applyImageName: ''
  })
  applyImagePreviewUrl.value = ''
  applyImageUploadResult.value = ''
  applyPreview.value = null
  applyImportDialogVisible.value = true
}

function openApplyEditDialog(record) {
  editingApplyId.value = record.applyId
  Object.assign(applyEditForm, {
    unitName: record.unitName || '', contactPerson: record.contactPerson || '',
    contactPhone: record.contactPhone || '', reason: record.reason || '',
    preLocation: record.preLocation || '', postLocation: record.postLocation || '',
    deviceName: record.deviceName || '',
    quantity: record.quantity == null ? '' : String(record.quantity),
    configParamsText: (record.configParams || []).join('\n'),
    serialNumbersText: (record.serialNumbers || []).join('\n'),
    assetOwnerSign: record.assetOwnerSign || '', applyUnitOwnerSign: record.applyUnitOwnerSign || '',
    receiverSign: record.receiverSign || '',
    applyImageBase64: '', applyImageContentType: '', applyImageName: ''
  })
  applyDialogVisible.value = true
}

async function submitApplyEdit() {
  if (!editingApplyId.value) return
  try {
    await updateApplyRecord(editingApplyId.value, buildPayloadFromForm(applyEditForm))
    showMessage('申请记录修改成功')
    applyDialogVisible.value = false
    await loadApplyRecords()
  } catch (error) {
    showMessage(error.message, 'error')
  }
}

async function doConfirmApply() {
  if (applySubmitting.value) return

  const payload = buildPayloadFromForm(applyForm)
  if (applyPreview.value) {
    payload.ocrData = { parsedFields: applyPreview.value.parsedFields || {}, recognitionTime: new Date().toISOString() }
  }

  applySubmitting.value = true
  try {
    const data = await confirmApply(payload)
    showMessage(`导入成功，记录ID：${data.applyId}`)
    await loadApplyRecords()
    await loadDevices()
    applyImportDialogVisible.value = false
  } catch (error) {
    console.error('提交错误:', error)
    showMessage(error.message || '提交失败', 'error')
  } finally {
    applySubmitting.value = false
  }
}

onBeforeUnmount(() => {
  if (applyImagePreviewUrl.value.startsWith('blob:')) {
    URL.revokeObjectURL(applyImagePreviewUrl.value)
  }
})

onMounted(loadDevices)
</script>

<template>
  <div class="page">
    <header class="topbar">
      <div>
        <h1>服务器设备管理平台</h1>
        <p class="sub-title">内网设备管理 / 申请导入确认</p>
      </div>
      <a class="screen-link" href="/">返回可视化大屏</a>
      <div class="tabs">
        <button :class="{ active: activeTab === 'device' }" @click="switchTab('device')">设备管理</button>
        <button :class="{ active: activeTab === 'apply' }" @click="switchTab('apply')">申请记录</button>
      </div>
    </header>

    <p v-if="message" :class="['notice', messageType]">{{ message }}</p>

    <!-- 设备管理面板 -->
    <section v-if="activeTab === 'device'" class="panel">
      <div class="summary-cards">
        <div class="summary-card"><span>设备总数</span><strong>{{ devicePage.total }}</strong></div>
        <div class="summary-card"><span>当前页在库</span><strong>{{ inStockCount }}</strong></div>
        <div class="summary-card"><span>当前页已领用</span><strong>{{ usedCount }}</strong></div>
      </div>

      <h2>设备列表</h2>
      <div class="row">
        <input v-model="deviceFilter.keyword" placeholder="关键字(设备名称/SN)" />
        <select v-model="deviceFilter.status">
          <option value="">全部状态</option>
          <option value="0">在库</option>
          <option value="1">已领用</option>
        </select>
        <button @click="deviceFilter.page = 1; loadDevices()">查询</button>
        <label class="upload-btn">
          Excel导入
          <input type="file" accept=".xlsx" @change="handleExcelImport" />
        </label>
        <button @click="deviceDialogVisible = true; resetDeviceForm()">新增设备</button>
      </div>

      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>设备名称</th>
            <th>SN</th>
            <th>状态</th>
            <th>位置</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in devicePage.records" :key="row.deviceId">
            <td>{{ row.deviceId }}</td>
            <td>{{ row.deviceName }}</td>
            <td>{{ row.snCode }}</td>
            <td><span :class="['status-tag', row.status === 0 ? 'ok' : 'warn']">{{ row.status === 0 ? '在库' : '已领用'
                }}</span></td>
            <td>{{ row.location || '-' }}</td>
            <td>
              <button class="secondary" @click="openParamsDialog(row)">参数</button>
              <button @click="fillForEdit(row)">编辑</button>
              <button class="danger" @click="removeDevice(row.deviceId)">删除</button>
            </td>
          </tr>
          <tr v-if="!devicePage.records.length">
            <td colspan="6" class="empty-row">暂无数据，请先导入或新增设备</td>
          </tr>
        </tbody>
      </table>

      <div class="pager">
        <button :disabled="deviceFilter.page <= 1" @click="goPage(deviceFilter.page - 1)">上一页</button>
        <span>第 {{ deviceFilter.page }} 页 / 共 {{ totalPages }} 页</span>
        <button :disabled="deviceFilter.page >= totalPages" @click="goPage(deviceFilter.page + 1)">下一页</button>
      </div>
    </section>

    <!-- 申请记录面板 -->
    <section v-else class="panel">
      <h2>申请记录列表</h2>
      <div class="apply-record-wrap">
        <div class="row apply-query-row">
          <input v-model="applyFilter.keyword" placeholder="关键字(单位/联系人/设备名称)" />
          <div class="apply-actions">
            <button @click="applyFilter.page = 1; loadApplyRecords()">查询记录</button>
            <button class="secondary import-toggle-btn" @click="openApplyImportDialog">导入申请</button>
          </div>
        </div>

        <table class="apply-record-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>设备名称</th>
              <th>数量</th>
              <th>领用单位</th>
              <th>联系人</th>
              <th>申请时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in applyPage.records" :key="row.applyId">
              <td>{{ row.applyId }}</td>
              <td>{{ row.deviceName }}</td>
              <td>{{ row.quantity }}</td>
              <td>{{ row.unitName }}</td>
              <td>{{ row.contactPerson }}</td>
              <td>{{ row.createdAt ? String(row.createdAt).replace('T', ' ') : '-' }}</td>
              <td><button class="secondary" @click="openApplyEditDialog(row)">修改</button></td>
            </tr>
            <tr v-if="!applyPage.records.length">
              <td colspan="7" class="empty-row">暂无申请记录</td>
            </tr>
          </tbody>
        </table>

        <div class="pager">
          <button :disabled="applyFilter.page <= 1" @click="goApplyPage(applyFilter.page - 1)">上一页</button>
          <span>第 {{ applyFilter.page }} 页 / 共 {{ applyTotalPages }} 页</span>
          <button :disabled="applyFilter.page >= applyTotalPages"
            @click="goApplyPage(applyFilter.page + 1)">下一页</button>
        </div>
      </div>
      <p class="import-hint">点击"导入申请"后在弹窗中上传图片并自动识别回填表单</p>
    </section>

    <p v-if="loading">加载中...</p>

    <!-- 设备参数弹窗 -->
    <div v-if="paramsDialogVisible" class="dialog-mask" @click.self="paramsDialogVisible = false">
      <div class="dialog">
        <h3>设备参数预览</h3>
        <ol>
          <li v-for="(item, idx) in currentParams" :key="idx">{{ item }}</li>
        </ol>
        <button @click="paramsDialogVisible = false">关闭</button>
      </div>
    </div>

    <!-- 设备编辑弹窗 -->
    <div v-if="deviceDialogVisible" class="dialog-mask" @click.self="deviceDialogVisible = false">
      <div class="dialog form-dialog">
        <h3>{{ editingId ? '编辑设备' : '新增设备' }}</h3>
        <div class="form-grid">
          <input v-model="deviceForm.deviceName" placeholder="设备名称" />
          <input v-model="deviceForm.snCode" placeholder="SN码" />
          <select v-model="deviceForm.status">
            <option :value="0">在库</option>
            <option :value="1">已领用</option>
          </select>
          <input v-model="deviceForm.location" placeholder="位置" />
          <textarea v-model="deviceForm.paramsText" rows="4" placeholder="参数列表，按换行或分号分隔"></textarea>
        </div>
        <div class="dialog-actions">
          <button @click="submitDevice">{{ editingId ? '保存修改' : '新增设备' }}</button>
          <button class="secondary" @click="deviceDialogVisible = false">取消</button>
        </div>
      </div>
    </div>

    <!-- 申请编辑弹窗 -->
    <div v-if="applyDialogVisible" class="dialog-mask" @click.self="applyDialogVisible = false">
      <div class="dialog form-dialog">
        <h3>修改申请记录</h3>
        <div class="form-grid">
          <div class="field"><label class="field-label">领用单位名称</label><input v-model="applyEditForm.unitName"
              placeholder="请输入领用单位名称" /></div>
          <div class="field"><label class="field-label">领用联系人</label><input v-model="applyEditForm.contactPerson"
              placeholder="请输入领用联系人" /></div>
          <div class="field"><label class="field-label">联系方式</label><input v-model="applyEditForm.contactPhone"
              placeholder="请输入联系方式" /></div>
          <div class="field"><label class="field-label">设备名称</label><input v-model="applyEditForm.deviceName"
              placeholder="请输入设备名称" /></div>
          <div class="field"><label class="field-label">数量</label><input v-model="applyEditForm.quantity"
              placeholder="请输入数量" /></div>
          <div class="field"><label class="field-label">领用前位置</label><input v-model="applyEditForm.preLocation"
              placeholder="请输入领用前位置" /></div>
          <div class="field"><label class="field-label">领用后位置</label><input v-model="applyEditForm.postLocation"
              placeholder="请输入领用后位置" /></div>
          <div class="field field-full"><label class="field-label">领用事由</label><textarea v-model="applyEditForm.reason"
              rows="3" placeholder="请输入领用事由"></textarea></div>
          <div class="field field-full"><label class="field-label">设备配置参数</label><textarea
              v-model="applyEditForm.configParamsText" rows="5" placeholder="请输入设备配置参数"></textarea></div>
          <div class="field field-full"><label class="field-label">设备序列号</label><textarea
              v-model="applyEditForm.serialNumbersText" rows="4" placeholder="请输入设备序列号，多个用逗号或换行分隔"></textarea></div>
        </div>
        <div class="dialog-actions">
          <button @click="submitApplyEdit">保存修改</button>
          <button class="secondary" @click="applyDialogVisible = false">取消</button>
        </div>
      </div>
    </div>

    <!-- 申请导入弹窗 -->
    <div v-if="applyImportDialogVisible" class="dialog-mask" @click.self="applyImportDialogVisible = false">
      <div class="dialog form-dialog import-dialog">
        <h3>申请导入（上传图片自动OCR识别回填）</h3>
        <div class="form-grid">
          <div class="field"><label class="field-label">领用单位名称</label><input v-model="applyForm.unitName"
              placeholder="自动识别领用单位名称" /></div>
          <div class="field"><label class="field-label">领用联系人</label><input v-model="applyForm.contactPerson"
              placeholder="自动识别领用联系人" /></div>
          <div class="field"><label class="field-label">联系方式</label><input v-model="applyForm.contactPhone"
              placeholder="自动识别联系方式" /></div>
          <div class="field"><label class="field-label">设备名称</label><input v-model="applyForm.deviceName"
              placeholder="自动识别设备名称" /></div>
          <div class="field"><label class="field-label">数量</label><input v-model="applyForm.quantity"
              placeholder="自动识别数量" /></div>
          <div class="field"><label class="field-label">领用前位置</label><input v-model="applyForm.preLocation"
              placeholder="自动识别领用前位置" /></div>
          <div class="field"><label class="field-label">领用后位置</label><input v-model="applyForm.postLocation"
              placeholder="自动识别领用后位置" /></div>
          <div class="field"><label class="field-label">资产负责人签字</label><input v-model="applyForm.assetOwnerSign"
              placeholder="请输入签字路径" /></div>
          <div class="field"><label class="field-label">领用单位负责人签字</label><input v-model="applyForm.applyUnitOwnerSign"
              placeholder="请输入签字路径" /></div>
          <div class="field"><label class="field-label">领用人签字</label><input v-model="applyForm.receiverSign"
              placeholder="请输入签字路径" /></div>
          <div class="field field-full"><label class="field-label">领用事由</label><textarea v-model="applyForm.reason"
              rows="3" placeholder="自动识别领用事由"></textarea></div>
          <div class="field field-full"><label class="field-label">设备配置参数</label><textarea
              v-model="applyForm.configParamsText" rows="5" placeholder="自动识别设备配置参数"></textarea></div>
          <div class="field field-full"><label class="field-label">设备序列号</label><textarea
              v-model="applyForm.serialNumbersText" rows="4" placeholder="自动识别设备序列号"></textarea></div>
        </div>

        <div class="row import-toolbar">
          <label class="upload-btn">
            {{ applyImageUploading ? '识别中...' : '上传申请表图片' }}
            <input type="file" accept="image/*" @change="handleApplyImageUpload" :disabled="applyImageUploading" />
          </label>
          <span class="upload-tip">{{ applyImageUploading ? '正在识别中...' : (applyImageUploadResult || '支持jpg / png / webp，上传后自动识别') }}</span>
        </div>

        <div v-if="applyImagePreviewUrl" class="image-preview">
          <p class="preview-title">申请图片预览</p>
          <img :src="applyImagePreviewUrl" alt="申请图片预览" />
        </div>

        <div class="dialog-actions">
          <button :disabled="applySubmitting" @click="doConfirmApply">{{ applySubmitting ? '导入中...' : '确认导入' }}</button>
          <button class="secondary" @click="applyImportDialogVisible = false">取消</button>
        </div>

        <div v-if="applyPreview?.parsedFields" ref="applyPreviewRef" class="preview">
          <p><strong>识别结果预览：</strong></p>
          <pre class="ocr-text">{{ JSON.stringify(applyPreview.parsedFields, null, 2) }}</pre>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 保持原有样式不变 */
.page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2em;
  font-family: Arial, sans-serif;
  color: #333;
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2em;
}

.sub-title {
  margin: 4px 0 0;
  font-size: 12px;
  color: #666;
}

.screen-link {
  margin-left: auto;
  margin-right: 12px;
  color: #0b66d1;
  text-decoration: none;
  font-size: 13px;
}

h1 {
  font-size: 1.8em;
  margin: 0;
}

.tabs {
  display: flex;
}

.tabs button {
  background: #eef2f7;
  color: #334155;
  border: 1px solid #d8e0ea;
  border-radius: 4px 4px 0 0;
  padding: 0.8em 1.2em;
  cursor: pointer;
  transition: all 0.2s ease;
}

.tabs button.active {
  background: #0b66d1;
  color: #fff;
  border-color: #0b66d1;
}

.notice {
  padding: 0.8em;
  margin-bottom: 1.5em;
  border-radius: 4px;
}

.notice.success {
  background: #e6ffed;
  color: #2f6627;
}

.notice.error {
  background: #ffe6e6;
  color: #a94442;
}

.panel {
  background: #fff;
  border: 1px solid #ddd;
  border-radius: 4px;
  padding: 2em;
  margin-bottom: 2em;
  box-shadow: 0 6px 20px rgba(16, 24, 40, 0.06);
}

.apply-record-wrap {
  margin-bottom: 1.5em;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  padding: 16px;
  background: #fcfdff;
}

.apply-query-row {
  align-items: center;
}

.apply-actions {
  flex: 0 0 auto;
  min-width: auto;
  display: flex;
  gap: 10px;
}

.apply-record-table thead th {
  background: #f1f5ff;
  color: #334155;
}

.apply-record-table tbody tr:hover {
  background: #f8fbff;
}

.import-hint {
  margin: 6px 0 14px;
  color: #64748b;
  font-size: 13px;
}

.import-dialog {
  max-height: 86vh;
}

.import-toolbar {
  margin-bottom: 0.5em;
}

h3 {
  margin: 1.2em 0 0.8em;
}

.summary-cards {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.summary-card {
  border: 1px solid #e6ebf1;
  background: #f8fbff;
  border-radius: 6px;
  padding: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.summary-card strong {
  color: #0b66d1;
}

.row {
  display: flex;
  flex-wrap: wrap;
  margin-bottom: 1em;
}

.row>* {
  flex: 1;
  min-width: 220px;
  margin-right: 1em;
}

.row>*:last-child {
  margin-right: 0;
}

input,
select,
textarea {
  width: 100%;
  padding: 0.8em;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1em;
}

input:focus,
select:focus,
textarea:focus {
  border-color: #007bff;
  outline: none;
}

button {
  background: #007bff;
  color: #fff;
  border: none;
  border-radius: 4px;
  padding: 0.8em 1.2em;
  cursor: pointer;
  font-size: 1em;
}

button:hover {
  background: #0056b3;
}

button.secondary {
  background: #64748b;
}

button.secondary:hover {
  background: #475569;
}

button:disabled {
  background: #ccc;
  cursor: not-allowed;
}

table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 2em;
}

th,
td {
  padding: 0.8em;
  text-align: left;
  border-bottom: 1px solid #ddd;
}

th {
  background: #f9f9f9;
}

.preview {
  background: #f9f9f9;
  padding: 1.2em;
  border-radius: 4px;
  margin-top: 1.5em;
  border: 1px solid #e5e7eb;
}

.ocr-text {
  background: #f6f8fa;
  padding: 10px;
  border-radius: 4px;
  font-size: 12px;
  max-height: 300px;
  overflow-y: auto;
  white-space: pre-wrap;
  word-break: break-all;
}

.upload-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: #409eff;
  color: #fff;
  border-radius: 4px;
  padding: 0.8em 1.2em;
  cursor: pointer;
  min-width: 120px;
}

.upload-btn input {
  display: none;
}

.upload-tip {
  color: #667085;
  font-size: 13px;
  align-self: center;
}

.image-preview {
  border: 1px solid #e5e7eb;
  background: #fafafa;
  border-radius: 6px;
  padding: 10px;
  margin-bottom: 1em;
}

.preview-title {
  margin: 0 0 8px;
  color: #475467;
  font-size: 13px;
}

.image-preview img {
  max-width: 100%;
  max-height: 260px;
  border-radius: 4px;
  display: block;
  border: 1px solid #e5e7eb;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 0.8em;
  margin-bottom: 1em;
}

.form-grid textarea {
  grid-column: 1 / -1;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.field-full {
  grid-column: 1 / -1;
}

.field-label {
  font-size: 13px;
  color: #475467;
}

.pager {
  display: flex;
  align-items: center;
  gap: 0.8em;
  margin-bottom: 1.2em;
}

.status-tag {
  display: inline-block;
  min-width: 58px;
  text-align: center;
  border-radius: 999px;
  padding: 2px 8px;
  font-size: 12px;
}

.status-tag.ok {
  color: #0f8a42;
  background: #e8faef;
}

.status-tag.warn {
  color: #a45b00;
  background: #fff6e8;
}

.empty-row {
  text-align: center;
  color: #8a94a6;
  padding: 20px 0;
}

button.danger {
  background: #dc3545;
}

button.danger:hover {
  background: #bb2d3b;
}

.dialog-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog {
  width: min(680px, 90vw);
  max-height: 70vh;
  overflow: auto;
  background: #fff;
  border-radius: 8px;
  padding: 16px;
}

.form-dialog {
  width: min(760px, 92vw);
}

.dialog-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.dialog h3 {
  margin-top: 0;
}
</style>