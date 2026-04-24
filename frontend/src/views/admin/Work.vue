<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <input class="form-control search-input" v-model="search" placeholder="搜索作品..." @input="debounceLoad" />
      <button class="btn btn-primary" type="button" @click="openCreate">+ 上传作品</button>
    </div>

    <div class="works-grid" v-if="!loading && list.length">
      <article class="card work-card" v-for="work in list" :key="work.id">
        <div class="work-thumb">
          <img :src="work.imageUrl" :alt="work.title" />
          <span class="work-rec-badge" v-if="work.isRecommended">
            <LineIcon name="star" size="13" />
            推荐
          </span>
        </div>
        <div class="work-info">
          <h4>{{ work.title }}</h4>
          <span><LineIcon name="camera" size="14" /> {{ work.author }}</span>
          <span v-if="work.shootingTarget"><LineIcon name="target" size="14" /> {{ work.shootingTarget }}</span>
        </div>
        <div class="work-actions">
          <button class="action-btn" type="button" @click="openEdit(work)">编辑</button>
          <button class="action-btn danger" type="button" @click="doDelete(work)">删除</button>
        </div>
      </article>
    </div>

    <div v-else-if="loading" class="works-grid">
      <div class="skeleton work-skeleton" v-for="item in 6" :key="item"></div>
    </div>

    <div v-else class="td-empty">暂无作品</div>

    <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="loadList" />

    <div class="modal-backdrop" v-if="showModal" @click.self="showModal = false">
      <div class="card modal-box">
        <div class="modal-header">
          <h3>{{ editing ? '编辑作品' : '上传作品' }}</h3>
          <button class="modal-close" type="button" aria-label="关闭" @click="showModal = false">
            <LineIcon name="close" size="18" />
          </button>
        </div>
        <form @submit.prevent="save" class="modal-form">
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">作品名称 *</label>
              <input class="form-control" v-model.trim="form.title" required />
            </div>
            <div class="form-group">
              <label class="form-label">作者 *</label>
              <input class="form-control" v-model.trim="form.author" required />
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">图片 URL *</label>
            <FileUploadInput
              v-model="form.imageUrl"
              accept="image/*"
              biz-type="work"
              button-text="上传图片"
              success-message="作品图片上传成功"
              placeholder="图片链接或上传后 URL"
              required
            />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">拍摄目标</label>
              <input class="form-control" v-model.trim="form.shootingTarget" placeholder="例如：M42 猎户座大星云" />
            </div>
            <div class="form-group">
              <label class="form-label">拍摄地点</label>
              <input class="form-control" v-model.trim="form.shootingLocation" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">拍摄时间</label>
              <input class="form-control" type="datetime-local" v-model="form.shootingTime" />
            </div>
            <div class="form-group">
              <label class="form-label">使用设备</label>
              <input class="form-control" v-model.trim="form.equipment" />
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">作品介绍</label>
            <textarea class="form-control" v-model.trim="form.description" rows="3" />
          </div>
          <label class="check-label">
            <input type="checkbox" v-model="form.isRecommended" />
            推荐展示（首页展示）
          </label>
          <div class="modal-footer">
            <button type="button" class="btn btn-ghost" @click="showModal = false">取消</button>
            <button type="submit" class="btn btn-primary" :disabled="saving">{{ saving ? '保存中...' : '保存' }}</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import FileUploadInput from '@/components/common/FileUploadInput.vue'
import LineIcon from '@/components/common/LineIcon.vue'
import Pagination from '@/components/common/Pagination.vue'
import { workApi } from '@/api/index.js'
import { useToastStore } from '@/stores/toast'

const toast = useToastStore()
const list = ref([])
const loading = ref(false)
const saving = ref(false)
const page = ref(1)
const pageSize = 12
const total = ref(0)
const search = ref('')
const showModal = ref(false)
const editing = ref(null)
const form = ref(defaultForm())

let timer = null

function defaultForm() {
  return {
    title: '',
    author: '',
    imageUrl: '',
    shootingTarget: '',
    shootingLocation: '',
    shootingTime: '',
    equipment: '',
    description: '',
    isRecommended: false,
    status: 'PUBLISHED'
  }
}

function debounceLoad() {
  clearTimeout(timer)
  timer = setTimeout(() => {
    page.value = 1
    loadList()
  }, 400)
}

async function loadList() {
  loading.value = true
  try {
    const res = await workApi.adminList({ page: page.value, size: pageSize, title: search.value })
    list.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || list.value.length
  } catch {
    list.value = []
    total.value = 0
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
  form.value = { ...row, shootingTime: row.shootingTime?.slice(0, 16) }
  showModal.value = true
}

async function save() {
  saving.value = true
  try {
    if (editing.value) {
      await workApi.update(editing.value.id, form.value)
      toast.success('更新成功')
    } else {
      await workApi.create(form.value)
      toast.success('上传成功')
    }
    showModal.value = false
    loadList()
  } catch (error) {
    toast.error(error.response?.data?.message || '操作失败')
  } finally {
    saving.value = false
  }
}

async function doDelete(row) {
  if (!confirm(`确认删除「${row.title}」？`)) return
  try {
    await workApi.remove(row.id)
    toast.success('已删除')
    loadList()
  } catch (error) {
    toast.error(error.response?.data?.message || '删除失败')
  }
}

onMounted(loadList)
</script>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.page-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
}

.search-input {
  width: 220px;
}

.works-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
}

.work-card {
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.work-thumb {
  position: relative;
  height: 160px;
  overflow: hidden;
}

.work-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.work-card:hover .work-thumb img {
  transform: scale(1.05);
}

.work-rec-badge {
  position: absolute;
  top: 0.5rem;
  right: 0.5rem;
  display: inline-flex;
  align-items: center;
  gap: 0.25rem;
  font-size: 0.72rem;
  background: rgba(246, 200, 61, 0.15);
  border: 1px solid rgba(246, 200, 61, 0.3);
  color: var(--color-gold);
  padding: 2px 8px;
  border-radius: var(--radius-full);
}

.work-info {
  padding: 0.75rem;
  flex: 1;
  display: grid;
  gap: 0.25rem;
}

.work-info h4 {
  font-size: 0.9rem;
  color: var(--color-text-primary);
}

.work-info span {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  font-size: 0.75rem;
  color: var(--color-text-muted);
}

.work-actions {
  padding: 0.5rem 0.75rem;
  border-top: 1px solid var(--color-border);
  display: flex;
  gap: 0.4rem;
}

.action-btn {
  padding: 4px 10px;
  border-radius: var(--radius-sm);
  background: rgba(79, 142, 247, 0.1);
  border: 1px solid rgba(79, 142, 247, 0.2);
  color: var(--color-primary);
  font-size: 0.78rem;
  transition: all 0.2s ease;
}

.action-btn.danger {
  background: rgba(248, 113, 113, 0.1);
  border-color: rgba(248, 113, 113, 0.2);
  color: var(--color-danger);
}

.td-empty {
  text-align: center;
  color: var(--color-text-muted);
  padding: 3rem;
}

.work-skeleton {
  height: 260px;
  border-radius: var(--radius-lg);
}

.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(4, 10, 24, 0.8);
  backdrop-filter: blur(8px);
  z-index: 2000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
}

.modal-box {
  width: min(560px, 100%);
  max-height: 92vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1.25rem 1.5rem;
  border-bottom: 1px solid var(--color-border);
}

.modal-header h3 {
  font-size: 1rem;
}

.modal-close {
  color: var(--color-text-muted);
}

.modal-form {
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.check-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.875rem;
  color: var(--color-text-secondary);
}

.check-label input {
  accent-color: var(--color-primary);
}

.modal-footer {
  display: flex;
  gap: 0.75rem;
  justify-content: flex-end;
  margin-top: 0.75rem;
}

@media (max-width: 1100px) {
  .works-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .works-grid,
  .form-row {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 560px) {
  .page-toolbar,
  .modal-footer {
    display: grid;
  }

  .search-input,
  .page-toolbar .btn {
    width: 100%;
  }

  .works-grid,
  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
