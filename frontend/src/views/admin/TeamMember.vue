<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <input class="form-control" style="width:240px" v-model="search" placeholder="搜索姓名 / 职务 / 部门..." @input="debounceLoad" />
        <select class="form-control" style="width:120px" v-model="filterStatus" @change="loadList">
          <option value="">全部状态</option>
          <option value="ENABLED">启用</option>
          <option value="DISABLED">禁用</option>
        </select>
      </div>
      <button class="btn btn-primary" @click="openCreate">+ 新增负责人</button>
    </div>

    <div class="card table-card">
      <table class="admin-table">
        <thead>
          <tr>
            <th>证件照</th>
            <th>姓名</th>
            <th>职务</th>
            <th>部门 / 年级</th>
            <th>职责</th>
            <th>排序</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading"><td colspan="8" class="td-loading">加载中...</td></tr>
          <tr v-else-if="!list.length"><td colspan="8" class="td-empty">暂无负责人</td></tr>
          <tr v-for="row in list" :key="row.id">
            <td>
              <div class="member-thumb">
                <img v-if="row.photoUrl" :src="row.photoUrl" :alt="row.name" />
                <span v-else>{{ initials(row.name) }}</span>
              </div>
            </td>
            <td class="td-name">{{ row.name }}</td>
            <td><span class="tag tag-primary">{{ row.positionTitle }}</span></td>
            <td>
              {{ row.departmentName || '—' }}
              <br>
              <span class="muted">{{ row.grade || '—' }}</span>
            </td>
            <td class="td-duty">{{ row.responsibility || '—' }}</td>
            <td>{{ row.sortOrder }}</td>
            <td>
              <span class="tag" :class="row.status === 'ENABLED' ? 'tag-success' : 'tag-muted'">
                {{ row.status === 'ENABLED' ? '启用' : '禁用' }}
              </span>
            </td>
            <td class="td-actions">
              <button class="action-btn" @click="openEdit(row)">编辑</button>
              <button class="action-btn" @click="toggleStatus(row)">{{ row.status === 'ENABLED' ? '禁用' : '启用' }}</button>
              <button class="action-btn danger" @click="doDelete(row)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="loadList" />

    <div class="modal-backdrop" v-if="showModal" @click.self="showModal=false">
      <div class="card modal-box">
        <div class="modal-header">
          <h3>{{ editing ? '编辑负责人' : '新增负责人' }}</h3>
          <button class="modal-close" @click="showModal=false">✕</button>
        </div>
        <form @submit.prevent="save" class="modal-form">
          <div class="member-form-layout">
            <div class="photo-editor">
              <label class="form-label">证件照</label>
              <div class="photo-preview">
                <img v-if="form.photoUrl" :src="form.photoUrl" :alt="form.name || '证件照预览'" />
                <div v-else class="photo-placeholder">
                  <span>{{ initials(form.name || '负责人') }}</span>
                  <em>3:4 证件照</em>
                </div>
              </div>
              <label class="upload-btn" :class="{ disabled: uploading }">
                {{ uploading ? '上传中...' : '上传照片' }}
                <input type="file" accept="image/*" :disabled="uploading" @change="uploadPhoto" />
              </label>
              <input class="form-control photo-url-input" v-model="form.photoUrl" placeholder="或粘贴图片URL" />
            </div>

            <div class="form-fields">
              <div class="form-row">
                <div class="form-group">
                  <label class="form-label">姓名 *</label>
                  <input class="form-control" v-model="form.name" required />
                </div>
                <div class="form-group">
                  <label class="form-label">职务 *</label>
                  <input class="form-control" v-model="form.positionTitle" required placeholder="如：社长 / 总负责人" />
                </div>
              </div>
              <div class="form-row">
                <div class="form-group">
                  <label class="form-label">部门</label>
                  <input class="form-control" v-model="form.departmentName" placeholder="如：社长团、观测部" />
                </div>
                <div class="form-group">
                  <label class="form-label">年级</label>
                  <input class="form-control" v-model="form.grade" placeholder="如：2023级" />
                </div>
              </div>
              <div class="form-row">
                <div class="form-group">
                  <label class="form-label">联系方式</label>
                  <input class="form-control" v-model="form.contact" placeholder="如：QQ / 微信 / 邮箱" />
                </div>
                <div class="form-group">
                  <label class="form-label">排序（小的在前）</label>
                  <input class="form-control" type="number" v-model.number="form.sortOrder" />
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">负责事项</label>
                <textarea class="form-control" v-model="form.responsibility" rows="2" placeholder="概括此负责人承担的工作" />
              </div>
              <div class="form-group">
                <label class="form-label">简介</label>
                <textarea class="form-control" v-model="form.profile" rows="3" placeholder="展示在负责人卡片中的补充介绍" />
              </div>
              <div class="form-row compact-row">
                <div class="form-group">
                  <label class="form-label">状态</label>
                  <select class="form-control" v-model="form.status">
                    <option value="ENABLED">启用展示</option>
                    <option value="DISABLED">禁用隐藏</option>
                  </select>
                </div>
              </div>
            </div>
          </div>

          <div class="modal-footer">
            <button type="button" class="btn btn-ghost" @click="showModal=false">取消</button>
            <button type="submit" class="btn btn-primary" :disabled="saving">{{ saving ? '保存中...' : '保存' }}</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Pagination from '@/components/common/Pagination.vue'
import { fileApi, teamMemberApi } from '@/api/index.js'
import { useToastStore } from '@/stores/toast'

const toast = useToastStore()
const list = ref([])
const loading = ref(false)
const saving = ref(false)
const uploading = ref(false)
const page = ref(1)
const pageSize = 12
const total = ref(0)
const search = ref('')
const filterStatus = ref('')
const showModal = ref(false)
const editing = ref(null)

const defaultForm = () => ({
  name: '',
  photoUrl: '',
  positionTitle: '',
  departmentName: '',
  grade: '',
  responsibility: '',
  contact: '',
  profile: '',
  sortOrder: 0,
  status: 'ENABLED'
})

const form = ref(defaultForm())

let debounceTimer = null
function debounceLoad() {
  clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => {
    page.value = 1
    loadList()
  }, 400)
}

async function loadList() {
  loading.value = true
  try {
    const res = await teamMemberApi.adminList({
      page: page.value,
      size: pageSize,
      title: search.value,
      status: filterStatus.value
    })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {
    list.value = []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = null
  form.value = defaultForm()
  showModal.value = true
}

function openEdit(row) {
  editing.value = row
  form.value = { ...defaultForm(), ...row }
  showModal.value = true
}

async function uploadPhoto(event) {
  const file = event.target.files?.[0]
  if (!file) return
  uploading.value = true
  try {
    const res = await fileApi.upload(file, 'team-member')
    form.value.photoUrl = res.data?.url || ''
    toast.success('照片上传成功')
  } catch (e) {
    toast.error(e.response?.data?.message || '照片上传失败')
  } finally {
    uploading.value = false
    event.target.value = ''
  }
}

async function save() {
  saving.value = true
  try {
    if (editing.value) {
      await teamMemberApi.update(editing.value.id, form.value)
      toast.success('更新成功')
    } else {
      await teamMemberApi.create(form.value)
      toast.success('创建成功')
    }
    showModal.value = false
    loadList()
  } catch (e) {
    toast.error(e.response?.data?.message || '操作失败')
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const status = row.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'
  try {
    await teamMemberApi.updateStatus(row.id, status)
    toast.success('状态已更新')
    loadList()
  } catch (e) {
    toast.error(e.response?.data?.message || '操作失败')
  }
}

async function doDelete(row) {
  if (!confirm(`确认删除负责人「${row.name}」？`)) return
  try {
    await teamMemberApi.remove(row.id)
    toast.success('已删除')
    loadList()
  } catch (e) {
    toast.error(e.response?.data?.message || '删除失败')
  }
}

function initials(name) {
  return String(name || '负责人').slice(0, 1)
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
.admin-table td { padding:.75rem 1rem;font-size:.875rem;color:var(--color-text-secondary);border-bottom:1px solid rgba(255,255,255,.04);vertical-align:middle; }
.admin-table tr:last-child td { border-bottom:none; }
.admin-table tr:hover td { background:rgba(255,255,255,.02); }
.member-thumb { width:46px;height:62px;border-radius:var(--radius-sm);overflow:hidden;border:1px solid var(--color-border);background:rgba(79,142,247,.1);display:grid;place-items:center;color:var(--color-primary);font-weight:700; }
.member-thumb img { width:100%;height:100%;object-fit:cover; }
.td-name { color:var(--color-text-primary) !important;font-weight:600;white-space:nowrap; }
.muted { color:var(--color-text-muted);font-size:.78rem; }
.td-duty { max-width:280px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap; }
.td-loading,.td-empty { text-align:center;color:var(--color-text-muted);padding:3rem !important; }
.td-actions { display:flex;gap:.4rem;flex-wrap:nowrap; }
.action-btn { padding:4px 10px;border-radius:var(--radius-sm);background:rgba(79,142,247,.1);border:1px solid rgba(79,142,247,.2);color:var(--color-primary);font-size:.78rem;cursor:pointer;transition:all .2s;white-space:nowrap; }
.action-btn:hover { background:rgba(79,142,247,.2); }
.action-btn.danger { background:rgba(248,113,113,.1);border-color:rgba(248,113,113,.2);color:var(--color-danger); }
.action-btn.danger:hover { background:rgba(248,113,113,.2); }
.modal-backdrop { position:fixed;inset:0;background:rgba(4,10,24,.8);backdrop-filter:blur(8px);z-index:2000;display:flex;align-items:center;justify-content:center;padding:1rem; }
.modal-box { width:100%;max-width:860px;max-height:92vh;overflow-y:auto; }
.modal-header { display:flex;align-items:center;justify-content:space-between;padding:1.25rem 1.5rem;border-bottom:1px solid var(--color-border); }
.modal-header h3 { font-size:1rem;font-weight:600; }
.modal-close { background:none;border:none;font-size:1.1rem;color:var(--color-text-muted);cursor:pointer;transition:color .2s; }
.modal-close:hover { color:var(--color-text-primary); }
.modal-form { padding:1.5rem;display:flex;flex-direction:column; }
.member-form-layout { display:grid;grid-template-columns:210px minmax(0,1fr);gap:1.5rem;align-items:start; }
.photo-editor { display:flex;flex-direction:column;gap:.75rem; }
.photo-preview { width:180px;aspect-ratio:3/4;border:1px solid var(--color-border);border-radius:var(--radius-md);overflow:hidden;background:rgba(255,255,255,.04); }
.photo-preview img { width:100%;height:100%;object-fit:cover; }
.photo-placeholder { height:100%;display:grid;place-items:center;align-content:center;gap:.65rem;color:var(--color-text-muted);background:linear-gradient(180deg,rgba(79,142,247,.14),rgba(255,255,255,.03)); }
.photo-placeholder span { width:58px;height:58px;border-radius:50%;display:grid;place-items:center;color:var(--color-primary);border:1px solid rgba(79,142,247,.3);background:rgba(79,142,247,.1);font-weight:800;font-size:1.35rem; }
.photo-placeholder em { font-style:normal;font-size:.76rem; }
.upload-btn { width:180px;display:flex;align-items:center;justify-content:center;padding:.55rem .75rem;border:1px solid rgba(79,142,247,.28);border-radius:var(--radius-full);background:rgba(79,142,247,.1);color:var(--color-primary);font-size:.85rem;cursor:pointer;transition:all .2s; }
.upload-btn:hover { background:rgba(79,142,247,.18); }
.upload-btn.disabled { opacity:.58;cursor:not-allowed; }
.upload-btn input { display:none; }
.photo-url-input { width:180px;font-size:.78rem; }
.form-fields { min-width:0; }
.form-row { display:grid;grid-template-columns:1fr 1fr;gap:1rem; }
.compact-row { max-width:260px; }
.modal-footer { display:flex;gap:.75rem;justify-content:flex-end;margin-top:1rem; }
@media(max-width:900px) {
  .member-form-layout { grid-template-columns:1fr; }
  .photo-preview,.upload-btn,.photo-url-input { width:180px; }
}
@media(max-width:640px) {
  .form-row { grid-template-columns:1fr; }
  .page-toolbar { align-items:stretch; }
  .toolbar-left { width:100%; }
}
</style>
