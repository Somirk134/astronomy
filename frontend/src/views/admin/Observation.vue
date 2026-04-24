<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <button class="btn btn-primary" @click="openCreate">+ 新建观星记录</button>
    </div>
    <div class="card table-card">
      <table class="admin-table">
        <thead><tr><th>标题</th><th>观测时间</th><th>地点</th><th>天气</th><th>观测目标</th><th>状态</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-if="loading"><td colspan="7" class="td-loading">加载中...</td></tr>
          <tr v-else-if="!list.length"><td colspan="7" class="td-empty">暂无记录</td></tr>
          <tr v-for="row in list" :key="row.id">
            <td class="td-title">{{ row.title }}</td>
            <td>{{ fmtDate(row.observationTime) }}</td>
            <td>{{ row.location }}</td>
            <td>{{ row.weather || '—' }}</td>
            <td class="td-targets">{{ row.targets || '—' }}</td>
            <td><span class="tag" :class="row.status==='PUBLISHED'?'tag-success':'tag-muted'">{{ row.status==='PUBLISHED'?'已发布':'草稿' }}</span></td>
            <td class="td-actions">
              <button class="action-btn" @click="openEdit(row)">编辑</button>
              <button class="action-btn danger" @click="doDelete(row)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="loadList" />

    <div class="modal-backdrop" v-if="showModal" @click.self="showModal=false">
      <div class="card modal-box modal-lg">
        <div class="modal-header">
          <h3>{{ editing ? '编辑观星记录' : '新建观星记录' }}</h3>
          <button class="modal-close" @click="showModal=false">✕</button>
        </div>
        <form @submit.prevent="save" class="modal-form">
          <div class="form-group">
            <label class="form-label">记录标题 *</label>
            <input class="form-control" v-model="form.title" required />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">观测时间 *</label>
              <input class="form-control" type="datetime-local" v-model="form.observationTime" required />
            </div>
            <div class="form-group">
              <label class="form-label">观测地点 *</label>
              <input class="form-control" v-model="form.location" required />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">天气情况</label>
              <input class="form-control" v-model="form.weather" placeholder="如：晴，能见度佳" />
            </div>
            <div class="form-group">
              <label class="form-label">大气视宁度</label>
              <input class="form-control" v-model="form.seeing" placeholder="如：良好/3/5" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">观测目标</label>
              <input class="form-control" v-model="form.targets" placeholder="M31, M42, 月球..." />
            </div>
            <div class="form-group">
              <label class="form-label">使用设备</label>
              <input class="form-control" v-model="form.equipment" />
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">封面图URL</label>
            <FileUploadInput
              v-model="form.coverUrl"
              accept="image/*"
              biz-type="observation-cover"
              button-text="上传封面"
              success-message="封面上传成功"
            />
          </div>
          <div class="form-group">
            <label class="form-label">观测内容详述 *</label>
            <textarea class="form-control" v-model="form.recordContent" rows="8" required />
          </div>
          <div class="form-group">
            <label class="form-label">状态</label>
            <select class="form-control" v-model="form.status">
              <option value="PUBLISHED">已发布</option>
              <option value="DRAFT">草稿</option>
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
import { observationApi } from '@/api/index.js'
import { useToastStore } from '@/stores/toast'

const toast = useToastStore()
const list = ref([])
const loading = ref(false)
const saving = ref(false)
const page = ref(1)
const pageSize = 15
const total = ref(0)
const showModal = ref(false)
const editing = ref(null)
const defaultForm = () => ({ title:'', observationTime:'', location:'', weather:'', seeing:'', targets:'', equipment:'', coverUrl:'', recordContent:'', status:'PUBLISHED' })
const form = ref(defaultForm())

function fmtDate(d) { return d ? new Date(d).toLocaleDateString('zh-CN') : '—' }

async function loadList() {
  loading.value = true
  try {
    const res = await observationApi.adminList({ page: page.value, size: pageSize })
    list.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch { list.value = [] } finally { loading.value = false }
}
function openCreate() { editing.value = null; form.value = defaultForm(); showModal.value = true }
function openEdit(row) { editing.value = row; form.value = { ...row, observationTime: row.observationTime?.slice(0,16) }; showModal.value = true }
async function save() {
  saving.value = true
  try {
    if (editing.value) { await observationApi.update(editing.value.id, form.value); toast.success('更新成功') }
    else { await observationApi.create(form.value); toast.success('创建成功') }
    showModal.value = false; loadList()
  } catch(e) { toast.error(e.response?.data?.message || '操作失败') }
  finally { saving.value = false }
}
async function doDelete(row) {
  if (!confirm(`确认删除「${row.title}」？`)) return
  try { await observationApi.remove(row.id); toast.success('已删除'); loadList() }
  catch(e) { toast.error(e.response?.data?.message || '删除失败') }
}
onMounted(loadList)
</script>

<style scoped>
.admin-page { display:flex;flex-direction:column;gap:1rem; }
.page-toolbar { display:flex;justify-content:flex-end; }
.table-card { overflow:hidden; }
.admin-table { width:100%;border-collapse:collapse; }
.admin-table th { padding:.75rem 1rem;text-align:left;font-size:.78rem;font-weight:600;color:var(--color-text-muted);border-bottom:1px solid var(--color-border);background:rgba(255,255,255,.02); }
.admin-table td { padding:.75rem 1rem;font-size:.875rem;color:var(--color-text-secondary);border-bottom:1px solid rgba(255,255,255,.04); }
.admin-table tr:hover td { background:rgba(255,255,255,.02); }
.td-loading,.td-empty { text-align:center;color:var(--color-text-muted);padding:3rem !important; }
.td-title { font-weight:500;color:var(--color-text-primary) !important;max-width:240px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap; }
.td-targets { max-width:160px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap; }
.td-actions { display:flex;gap:.4rem; }
.action-btn { padding:4px 10px;border-radius:var(--radius-sm);background:rgba(79,142,247,.1);border:1px solid rgba(79,142,247,.2);color:var(--color-primary);font-size:.78rem;cursor:pointer;transition:all .2s;white-space:nowrap; }
.action-btn.danger { background:rgba(248,113,113,.1);border-color:rgba(248,113,113,.2);color:var(--color-danger); }
.modal-backdrop { position:fixed;inset:0;background:rgba(4,10,24,.8);backdrop-filter:blur(8px);z-index:2000;display:flex;align-items:center;justify-content:center;padding:1rem; }
.modal-box { width:100%;max-width:680px;max-height:92vh;overflow-y:auto; }
.modal-header { display:flex;align-items:center;justify-content:space-between;padding:1.25rem 1.5rem;border-bottom:1px solid var(--color-border); }
.modal-header h3 { font-size:1rem;font-weight:600; }
.modal-close { background:none;border:none;font-size:1.1rem;color:var(--color-text-muted);cursor:pointer; }
.modal-form { padding:1.5rem;display:flex;flex-direction:column; }
.form-row { display:grid;grid-template-columns:1fr 1fr;gap:1rem; }
.modal-footer { display:flex;gap:.75rem;justify-content:flex-end;margin-top:.75rem; }
</style>
