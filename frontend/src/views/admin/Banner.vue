<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <button class="btn btn-primary" @click="openCreate">+ 新增Banner</button>
    </div>
    <div class="card table-card">
      <table class="admin-table">
        <thead><tr><th>预览</th><th>标题</th><th>位置</th><th>排序</th><th>状态</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-if="loading"><td colspan="6" class="td-loading">加载中...</td></tr>
          <tr v-else-if="!list.length"><td colspan="6" class="td-empty">暂无Banner</td></tr>
          <tr v-for="row in list" :key="row.id">
            <td><img v-if="row.imageUrl" :src="row.imageUrl" style="width:80px;height:44px;object-fit:cover;border-radius:6px;border:1px solid var(--color-border)" /></td>
            <td>{{ row.title }}<br><span style="font-size:.78rem;color:var(--color-text-muted)">{{ row.subtitle }}</span></td>
            <td><span class="tag tag-primary">{{ row.positionCode }}</span></td>
            <td>{{ row.sortOrder }}</td>
            <td><span class="tag" :class="row.status==='ENABLED'?'tag-success':'tag-muted'">{{ row.status==='ENABLED'?'启用':'禁用' }}</span></td>
            <td class="td-actions">
              <button class="action-btn" @click="openEdit(row)">编辑</button>
              <button class="action-btn" @click="toggleStatus(row)">{{ row.status==='ENABLED'?'禁用':'启用' }}</button>
              <button class="action-btn danger" @click="doDelete(row)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="loadList" />

    <div class="modal-backdrop" v-if="showModal" @click.self="showModal=false">
      <div class="card modal-box" style="max-width:520px">
        <div class="modal-header">
          <h3>{{ editing ? '编辑Banner' : '新增Banner' }}</h3>
          <button class="modal-close" @click="showModal=false">✕</button>
        </div>
        <form @submit.prevent="save" class="modal-form">
          <div class="form-group">
            <label class="form-label">标题 *</label>
            <input class="form-control" v-model="form.title" required />
          </div>
          <div class="form-group">
            <label class="form-label">副标题</label>
            <input class="form-control" v-model="form.subtitle" />
          </div>
          <div class="form-group">
            <label class="form-label">图片URL *</label>
            <FileUploadInput
              v-model="form.imageUrl"
              accept="image/*"
              biz-type="banner"
              button-text="上传图片"
              success-message="图片上传成功"
              placeholder="https://..."
              required
            />
          </div>
          <div class="form-group">
            <label class="form-label">跳转链接</label>
            <input class="form-control" v-model="form.linkUrl" placeholder="点击跳转地址（可选）" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">显示位置</label>
              <select class="form-control" v-model="form.positionCode">
                <option value="HOME">首页</option>
                <option value="ACTIVITY">活动页</option>
                <option value="RECRUIT">招新页</option>
              </select>
            </div>
            <div class="form-group">
              <label class="form-label">排序（小的在前）</label>
              <input class="form-control" type="number" v-model="form.sortOrder" />
            </div>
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
import { bannerApi } from '@/api/index.js'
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
const defaultForm = () => ({ title:'', subtitle:'', imageUrl:'', linkUrl:'', positionCode:'HOME', sortOrder:0 })
const form = ref(defaultForm())

async function loadList() {
  loading.value = true
  try {
    const res = await bannerApi.list({ page: page.value, size: pageSize })
    list.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch { list.value = [] } finally { loading.value = false }
}
function openCreate() { editing.value = null; form.value = defaultForm(); showModal.value = true }
function openEdit(row) { editing.value = row; form.value = { ...row }; showModal.value = true }
async function save() {
  saving.value = true
  try {
    if (editing.value) { await bannerApi.update(editing.value.id, form.value); toast.success('更新成功') }
    else { await bannerApi.create(form.value); toast.success('创建成功') }
    showModal.value = false; loadList()
  } catch(e) { toast.error(e.response?.data?.message || '操作失败') }
  finally { saving.value = false }
}
async function toggleStatus(row) {
  const s = row.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'
  try { await bannerApi.updateStatus(row.id, s); toast.success('状态更新'); loadList() }
  catch(e) { toast.error(e.response?.data?.message || '操作失败') }
}
async function doDelete(row) {
  if (!confirm(`确认删除Banner「${row.title}」？`)) return
  try { await bannerApi.remove(row.id); toast.success('已删除'); loadList() }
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
.td-actions { display:flex;gap:.4rem; }
.action-btn { padding:4px 10px;border-radius:var(--radius-sm);background:rgba(79,142,247,.1);border:1px solid rgba(79,142,247,.2);color:var(--color-primary);font-size:.78rem;cursor:pointer;transition:all .2s;white-space:nowrap; }
.action-btn.danger { background:rgba(248,113,113,.1);border-color:rgba(248,113,113,.2);color:var(--color-danger); }
.modal-backdrop { position:fixed;inset:0;background:rgba(4,10,24,.8);backdrop-filter:blur(8px);z-index:2000;display:flex;align-items:center;justify-content:center;padding:1rem; }
.modal-box { width:100%;max-height:92vh;overflow-y:auto; }
.modal-header { display:flex;align-items:center;justify-content:space-between;padding:1.25rem 1.5rem;border-bottom:1px solid var(--color-border); }
.modal-header h3 { font-size:1rem;font-weight:600; }
.modal-close { background:none;border:none;font-size:1.1rem;color:var(--color-text-muted);cursor:pointer; }
.modal-form { padding:1.5rem;display:flex;flex-direction:column; }
.form-row { display:grid;grid-template-columns:1fr 1fr;gap:1rem; }
.modal-footer { display:flex;gap:.75rem;justify-content:flex-end;margin-top:.75rem; }
</style>
