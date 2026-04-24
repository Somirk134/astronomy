<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <input class="form-control" style="width:200px" v-model="search" placeholder="搜索活动..." @input="debounceLoad" />
        <select class="form-control" style="width:130px" v-model="filterType" @change="loadList">
          <option value="">全部类型</option>
          <option value="OFFLINE">线下活动</option>
          <option value="ONLINE">线上活动</option>
          <option value="OBSERVATION">观星活动</option>
          <option value="LECTURE">讲座</option>
        </select>
      </div>
      <button class="btn btn-primary" @click="openCreate">+ 新建活动</button>
    </div>

    <div class="card table-card">
      <table class="admin-table">
        <thead>
          <tr><th>活动名称</th><th>类型</th><th>开始时间</th><th>地点</th><th>报名</th><th>状态</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-if="loading"><td colspan="7" class="td-loading">加载中...</td></tr>
          <tr v-else-if="!list.length"><td colspan="7" class="td-empty">暂无数据</td></tr>
          <tr v-for="row in list" :key="row.id">
            <td class="td-title">{{ row.title }}</td>
            <td><span class="tag tag-primary">{{ typeLabel(row.activityType) }}</span></td>
            <td>{{ fmtDate(row.activityStart) }}</td>
            <td>{{ row.location || '—' }}</td>
            <td>
              <span class="tag" :class="row.signupEnabled?'tag-success':'tag-muted'">
                {{ row.signupEnabled?'开启':'关闭' }}
              </span>
            </td>
            <td>
              <span class="tag" :class="statusClass(row.status)">{{ statusLabel(row.status) }}</span>
            </td>
            <td class="td-actions">
              <button class="action-btn" @click="openEdit(row)">编辑</button>
              <button class="action-btn" @click="$router.push(`/admin/activity/${row.id}/signups`)">报名</button>
              <button class="action-btn" v-if="row.status==='DRAFT'" @click="doPublish(row)">发布</button>
              <button class="action-btn danger" @click="doDelete(row)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="loadList" />

    <!-- Modal -->
    <div class="modal-backdrop" v-if="showModal" @click.self="showModal=false">
      <div class="card modal-box modal-lg">
        <div class="modal-header">
          <h3>{{ editing ? '编辑活动' : '新建活动' }}</h3>
          <button class="modal-close" @click="showModal=false">✕</button>
        </div>
        <form @submit.prevent="save" class="modal-form">
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">活动名称 *</label>
              <input class="form-control" v-model="form.title" required />
            </div>
            <div class="form-group">
              <label class="form-label">活动类型 *</label>
              <select class="form-control" v-model="form.activityType" required>
                <option value="OFFLINE">线下活动</option>
                <option value="ONLINE">线上活动</option>
                <option value="OBSERVATION">观星活动</option>
                <option value="LECTURE">讲座</option>
                <option value="OTHER">其他</option>
              </select>
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">开始时间 *</label>
              <input class="form-control" type="datetime-local" v-model="form.activityStart" required />
            </div>
            <div class="form-group">
              <label class="form-label">结束时间</label>
              <input class="form-control" type="datetime-local" v-model="form.activityEnd" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">活动地点</label>
              <input class="form-control" v-model="form.location" />
            </div>
            <div class="form-group">
              <label class="form-label">名额上限</label>
              <input class="form-control" type="number" v-model="form.capacity" />
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">封面图URL</label>
            <FileUploadInput
              v-model="form.coverUrl"
              accept="image/*"
              biz-type="activity-cover"
              button-text="上传封面"
              success-message="封面上传成功"
            />
          </div>
          <div class="form-group">
            <label class="form-label">摘要</label>
            <textarea class="form-control" v-model="form.summary" rows="2" />
          </div>
          <div class="form-group">
            <label class="form-label">活动内容 *</label>
            <textarea class="form-control" v-model="form.content" rows="8" required />
          </div>
          <div class="form-check-row">
            <label class="check-label"><input type="checkbox" v-model="form.signupEnabled" /> 开启报名</label>
          </div>
          <div class="form-row" v-if="form.signupEnabled">
            <div class="form-group">
              <label class="form-label">报名开始时间</label>
              <input class="form-control" type="datetime-local" v-model="form.signupStart" />
            </div>
            <div class="form-group">
              <label class="form-label">报名截止时间</label>
              <input class="form-control" type="datetime-local" v-model="form.signupEnd" />
            </div>
          </div>
          <div class="form-group" v-if="form.signupEnabled">
            <label class="form-label">公示名单模式</label>
            <select class="form-control" v-model="form.publicNameMode">
              <option value="NONE">不公示</option>
              <option value="APPROVED">公示已通过名单</option>
              <option value="ALL">公示所有报名</option>
            </select>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-ghost" @click="showModal=false">取消</button>
            <button type="submit" class="btn btn-primary" :disabled="saving">{{ saving?'保存中...':'保存' }}</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import FileUploadInput from '@/components/common/FileUploadInput.vue'
import Pagination from '@/components/common/Pagination.vue'
import { activityApi } from '@/api/index.js'
import { useToastStore } from '@/stores/toast'

const toast = useToastStore()
const list = ref([])
const loading = ref(false)
const saving = ref(false)
const page = ref(1)
const pageSize = 15
const total = ref(0)
const search = ref('')
const filterType = ref('')
const showModal = ref(false)
const editing = ref(null)

const defaultForm = () => ({ title:'', activityType:'OFFLINE', activityStart:'', activityEnd:'', location:'', capacity:null, coverUrl:'', summary:'', content:'', signupEnabled:false, signupStart:'', signupEnd:'', publicNameMode:'NONE' })
const form = ref(defaultForm())

const types = { OFFLINE:'线下活动', ONLINE:'线上活动', OBSERVATION:'观星活动', LECTURE:'讲座', OTHER:'其他' }
function typeLabel(v) { return types[v] || v }
function fmtDate(d) { return d ? new Date(d).toLocaleString('zh-CN',{month:'short',day:'numeric',hour:'2-digit',minute:'2-digit'}) : '—' }
function statusLabel(s) { const m={DRAFT:'草稿',PUBLISHED:'已发布',CANCELLED:'已取消',FINISHED:'已结束'}; return m[s]||s }
function statusClass(s) { const m={DRAFT:'tag-muted',PUBLISHED:'tag-success',CANCELLED:'tag-danger',FINISHED:'tag-muted'}; return m[s]||'tag-muted' }

let dt = null
function debounceLoad() { clearTimeout(dt); dt = setTimeout(()=>{ page.value=1; loadList() }, 400) }

async function loadList() {
  loading.value = true
  try {
    const res = await activityApi.adminList({ page: page.value, size: pageSize, title: search.value, activityType: filterType.value })
    list.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch { list.value = [] } finally { loading.value = false }
}

function openCreate() { editing.value = null; form.value = defaultForm(); showModal.value = true }
function openEdit(row) {
  editing.value = row
  form.value = { ...row, signupEnabled: !!row.signupEnabled,
    activityStart: row.activityStart?.slice(0,16), activityEnd: row.activityEnd?.slice(0,16),
    signupStart: row.signupStart?.slice(0,16), signupEnd: row.signupEnd?.slice(0,16) }
  showModal.value = true
}

async function save() {
  saving.value = true
  try {
    if (editing.value) { await activityApi.update(editing.value.id, form.value); toast.success('更新成功') }
    else { await activityApi.create(form.value); toast.success('创建成功') }
    showModal.value = false; loadList()
  } catch(e) { toast.error(e.response?.data?.message || '操作失败') }
  finally { saving.value = false }
}

async function doPublish(row) {
  if (!confirm(`确认发布「${row.title}」？`)) return
  try { await activityApi.publish(row.id); toast.success('已发布'); loadList() }
  catch(e) { toast.error(e.response?.data?.message || '操作失败') }
}
async function doDelete(row) {
  if (!confirm(`确认删除「${row.title}」？`)) return
  try { await activityApi.remove(row.id); toast.success('已删除'); loadList() }
  catch(e) { toast.error(e.response?.data?.message || '删除失败') }
}

onMounted(loadList)
</script>

<style scoped>
.admin-page { display:flex;flex-direction:column;gap:1rem; }
.page-toolbar { display:flex;justify-content:space-between;align-items:center;gap:1rem;flex-wrap:wrap; }
.toolbar-left { display:flex;gap:.5rem;flex-wrap:wrap; }
.table-card { overflow:hidden; }
.admin-table { width:100%;border-collapse:collapse; }
.admin-table th { padding:.75rem 1rem;text-align:left;font-size:.78rem;font-weight:600;text-transform:uppercase;letter-spacing:.08em;color:var(--color-text-muted);border-bottom:1px solid var(--color-border);background:rgba(255,255,255,.02); }
.admin-table td { padding:.75rem 1rem;font-size:.875rem;color:var(--color-text-secondary);border-bottom:1px solid rgba(255,255,255,.04); }
.admin-table tr:last-child td { border-bottom:none; }
.admin-table tr:hover td { background:rgba(255,255,255,.02); }
.td-loading,.td-empty { text-align:center;color:var(--color-text-muted);padding:3rem !important; }
.td-title { max-width:280px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;color:var(--color-text-primary) !important;font-weight:500; }
.td-actions { display:flex;gap:.4rem; }
.action-btn { padding:4px 10px;border-radius:var(--radius-sm);background:rgba(79,142,247,.1);border:1px solid rgba(79,142,247,.2);color:var(--color-primary);font-size:.78rem;cursor:pointer;transition:all .2s;white-space:nowrap; }
.action-btn:hover { background:rgba(79,142,247,.2); }
.action-btn.danger { background:rgba(248,113,113,.1);border-color:rgba(248,113,113,.2);color:var(--color-danger); }
.modal-backdrop { position:fixed;inset:0;background:rgba(4,10,24,.8);backdrop-filter:blur(8px);z-index:2000;display:flex;align-items:center;justify-content:center;padding:1rem; }
.modal-box { width:100%;max-width:720px;max-height:92vh;overflow-y:auto; }
.modal-header { display:flex;align-items:center;justify-content:space-between;padding:1.25rem 1.5rem;border-bottom:1px solid var(--color-border); }
.modal-header h3 { font-size:1rem;font-weight:600; }
.modal-close { background:none;border:none;font-size:1.1rem;color:var(--color-text-muted);cursor:pointer; }
.modal-form { padding:1.5rem;display:flex;flex-direction:column; }
.form-row { display:grid;grid-template-columns:1fr 1fr;gap:1rem; }
.form-check-row { margin-bottom:.75rem; }
.check-label { display:flex;align-items:center;gap:.5rem;font-size:.875rem;color:var(--color-text-secondary);cursor:pointer; }
.check-label input { accent-color:var(--color-primary); }
.modal-footer { display:flex;gap:.75rem;justify-content:flex-end;margin-top:.75rem; }
</style>
