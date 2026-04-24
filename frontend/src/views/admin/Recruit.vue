<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <button class="btn btn-primary" @click="openCreate">+ 新建招募批次</button>
    </div>
    <div class="card table-card">
      <table class="admin-table">
        <thead><tr><th>招募标题</th><th>开始时间</th><th>结束时间</th><th>状态</th><th>QQ群</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-if="loading"><td colspan="6" class="td-loading">加载中...</td></tr>
          <tr v-else-if="!list.length"><td colspan="6" class="td-empty">暂无数据</td></tr>
          <tr v-for="row in list" :key="row.id">
            <td class="td-title">{{ row.title }}</td>
            <td>{{ fmtDate(row.startTime) }}</td>
            <td>{{ fmtDate(row.endTime) }}</td>
            <td><span class="tag" :class="statusClass(row.status)">{{ statusLabel(row.status) }}</span></td>
            <td>{{ row.qqGroup || '—' }}</td>
            <td class="td-actions">
              <button class="action-btn" @click="openEdit(row)">编辑</button>
              <button class="action-btn" @click="$router.push(`/admin/recruit/${row.id}/signups`)">报名列表</button>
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
          <h3>{{ editing ? '编辑招募批次' : '新建招募批次' }}</h3>
          <button class="modal-close" @click="showModal=false">✕</button>
        </div>
        <form @submit.prevent="save" class="modal-form">
          <div class="form-group">
            <label class="form-label">招募标题 *</label>
            <input class="form-control" v-model="form.title" required />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">开始时间 *</label>
              <input class="form-control" type="datetime-local" v-model="form.startTime" required />
            </div>
            <div class="form-group">
              <label class="form-label">结束时间 *</label>
              <input class="form-control" type="datetime-local" v-model="form.endTime" required />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">负责人姓名</label>
              <input class="form-control" v-model="form.contactName" />
            </div>
            <div class="form-group">
              <label class="form-label">联系账号</label>
              <input class="form-control" v-model="form.contactAccount" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">QQ群号</label>
              <input class="form-control" v-model="form.qqGroup" />
            </div>
            <div class="form-group">
              <label class="form-label">公示名单模式</label>
              <select class="form-control" v-model="form.publicNameMode">
                <option value="NONE">不公示</option>
                <option value="APPROVED">仅已通过</option>
                <option value="ALL">所有报名</option>
              </select>
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">招募介绍 *</label>
            <textarea class="form-control" v-model="form.intro" rows="8" required placeholder="招募介绍内容（支持HTML）" />
          </div>
          <div class="form-group">
            <label class="form-label">状态</label>
            <select class="form-control" v-model="form.status">
              <option value="DRAFT">草稿</option>
              <option value="PUBLISHED">开放中</option>
              <option value="CLOSED">已关闭</option>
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
import Pagination from '@/components/common/Pagination.vue'
import { recruitApi } from '@/api/index.js'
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
const defaultForm = () => ({ title:'', startTime:'', endTime:'', contactName:'', contactAccount:'', qqGroup:'', publicNameMode:'NONE', intro:'', status:'DRAFT' })
const form = ref(defaultForm())

function fmtDate(d) { return d ? new Date(d).toLocaleDateString('zh-CN') : '—' }
function statusLabel(s) { return { DRAFT:'草稿', ACTIVE:'开放中', PUBLISHED:'开放中', CLOSED:'已关闭' }[s] || s }
function statusClass(s) { return { DRAFT:'tag-muted', ACTIVE:'tag-success', PUBLISHED:'tag-success', CLOSED:'tag-muted' }[s] || 'tag-muted' }

async function loadList() {
  loading.value = true
  try {
    const res = await recruitApi.adminList({ page: page.value, size: pageSize })
    list.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch { list.value = [] } finally { loading.value = false }
}
function openCreate() { editing.value = null; form.value = defaultForm(); showModal.value = true }
function openEdit(row) {
  editing.value = row
  form.value = { ...row, startTime: row.startTime?.slice(0,16), endTime: row.endTime?.slice(0,16) }
  showModal.value = true
}
async function save() {
  saving.value = true
  try {
    if (editing.value) { await recruitApi.update(editing.value.id, form.value); toast.success('更新成功') }
    else { await recruitApi.create(form.value); toast.success('创建成功') }
    showModal.value = false; loadList()
  } catch(e) { toast.error(e.response?.data?.message || '操作失败') }
  finally { saving.value = false }
}
async function doDelete(row) {
  if (!confirm(`确认删除「${row.title}」？`)) return
  try { await recruitApi.remove(row.id); toast.success('已删除'); loadList() }
  catch(e) { toast.error(e.response?.data?.message || '删除失败') }
}
onMounted(loadList)
</script>

<style scoped>
.admin-page { display:flex;flex-direction:column;gap:1rem; }
.page-toolbar { display:flex;justify-content:flex-end; }
.table-card { overflow:hidden; }
.admin-table { width:100%;border-collapse:collapse; }
.admin-table th { padding:.75rem 1rem;text-align:left;font-size:.78rem;font-weight:600;text-transform:uppercase;letter-spacing:.08em;color:var(--color-text-muted);border-bottom:1px solid var(--color-border);background:rgba(255,255,255,.02); }
.admin-table td { padding:.75rem 1rem;font-size:.875rem;color:var(--color-text-secondary);border-bottom:1px solid rgba(255,255,255,.04); }
.admin-table tr:hover td { background:rgba(255,255,255,.02); }
.td-loading,.td-empty { text-align:center;color:var(--color-text-muted);padding:3rem !important; }
.td-title { font-weight:600;color:var(--color-text-primary) !important; }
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
