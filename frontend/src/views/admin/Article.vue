<template>
  <div class="admin-page">
    <!-- 文章管理 -->
    <div class="page-toolbar">
      <div class="toolbar-left">
        <input class="form-control" style="width:240px" v-model="search" placeholder="搜索文章标题..." @input="debounceLoad" />
        <select class="form-control" style="width:140px" v-model="filterType" @change="loadList">
          <option value="">全部类型</option>
          <option value="NEWS">社团新闻</option>
          <option value="NOTICE">活动通知</option>
          <option value="ASTRO_INFO">天文资讯</option>
          <option value="SCIENCE">天文科普</option>
        </select>
        <select class="form-control" style="width:120px" v-model="filterStatus" @change="loadList">
          <option value="">全部状态</option>
          <option value="DRAFT">草稿</option>
          <option value="PUBLISHED">已发布</option>
        </select>
      </div>
      <button class="btn btn-primary" @click="openCreate">+ 新建文章</button>
    </div>

    <div class="card table-card">
      <table class="admin-table">
        <thead>
          <tr>
            <th>标题</th><th>类型</th><th>作者</th><th>状态</th><th>浏览量</th><th>发布时间</th><th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading"><td colspan="7" class="td-loading">加载中...</td></tr>
          <tr v-else-if="!list.length"><td colspan="7" class="td-empty">暂无数据</td></tr>
          <tr v-for="row in list" :key="row.id">
            <td class="td-title">
              <span :class="{ 'top-badge': row.isTop }">{{ row.isTop ? '[置顶] ' : '' }}</span>
              {{ row.title }}
            </td>
            <td><span class="tag tag-primary">{{ typeLabel(row.articleType) }}</span></td>
            <td>{{ row.author || '—' }}</td>
            <td>
              <span class="tag" :class="row.status==='PUBLISHED'?'tag-success':'tag-muted'">
                {{ row.status==='PUBLISHED'?'已发布':'草稿' }}
              </span>
            </td>
            <td>{{ row.viewCount }}</td>
            <td>{{ fmtDate(row.publishedAt) }}</td>
            <td class="td-actions">
              <button class="action-btn" @click="openEdit(row)">编辑</button>
              <button class="action-btn" v-if="row.status==='DRAFT'" @click="doPublish(row)">发布</button>
              <button class="action-btn" v-else @click="doUnpublish(row)">撤回</button>
              <button class="action-btn danger" @click="doDelete(row)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="loadList" />

    <!-- 弹窗 -->
    <div class="modal-backdrop" v-if="showModal" @click.self="showModal=false">
      <div class="card modal-box modal-lg">
        <div class="modal-header">
          <h3>{{ editing ? '编辑文章' : '新建文章' }}</h3>
          <button class="modal-close" @click="showModal=false">✕</button>
        </div>
        <form @submit.prevent="saveArticle" class="modal-form">
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">标题 *</label>
              <input class="form-control" v-model="form.title" required placeholder="文章标题" />
            </div>
            <div class="form-group">
              <label class="form-label">类型 *</label>
              <select class="form-control" v-model="form.articleType" required>
                <option value="NEWS">社团新闻</option>
                <option value="NOTICE">活动通知</option>
                <option value="ASTRO_INFO">天文资讯</option>
                <option value="SCIENCE">天文科普</option>
              </select>
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">作者</label>
              <input class="form-control" v-model="form.author" placeholder="作者姓名" />
            </div>
            <div class="form-group">
              <label class="form-label">封面图URL</label>
              <FileUploadInput
                v-model="form.coverUrl"
                accept="image/*"
                biz-type="article-cover"
                button-text="上传封面"
                success-message="封面上传成功"
                placeholder="封面图片链接"
              />
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">摘要</label>
            <textarea class="form-control" v-model="form.summary" rows="2" placeholder="文章摘要（可选）" />
          </div>
          <div class="form-group">
            <label class="form-label">内容 *</label>
            <textarea class="form-control" v-model="form.content" rows="10" required placeholder="文章内容（支持HTML）" />
          </div>
          <div class="form-check-row">
            <label class="check-label">
              <input type="checkbox" v-model="form.isTop" /> 置顶显示
            </label>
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
import { articleApi } from '@/api/index.js'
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
const filterStatus = ref('')
const showModal = ref(false)
const editing = ref(null)

const defaultForm = () => ({ title:'', articleType:'NEWS', author:'', coverUrl:'', summary:'', content:'', isTop:false })
const form = ref(defaultForm())

const typeMap = { NEWS:'社团新闻', NOTICE:'活动通知', ASTRO_INFO:'天文资讯', SCIENCE:'天文科普' }
function typeLabel(v) { return typeMap[v] || v }
function fmtDate(d) { return d ? new Date(d).toLocaleDateString('zh-CN') : '—' }

let debounceTimer = null
function debounceLoad() {
  clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => { page.value=1; loadList() }, 400)
}

async function loadList() {
  loading.value = true
  try {
    const res = await articleApi.adminList({ page: page.value, size: pageSize, title: search.value, articleType: filterType.value, status: filterStatus.value })
    list.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch { list.value = [] } finally { loading.value = false }
}

function openCreate() { editing.value = null; form.value = defaultForm(); showModal.value = true }
function openEdit(row) { editing.value = row; form.value = { ...row, isTop: !!row.isTop }; showModal.value = true }

async function saveArticle() {
  saving.value = true
  try {
    if (editing.value) {
      await articleApi.update(editing.value.id, form.value)
      toast.success('更新成功')
    } else {
      await articleApi.create(form.value)
      toast.success('创建成功')
    }
    showModal.value = false
    loadList()
  } catch(e) { toast.error(e.response?.data?.message || '操作失败') }
  finally { saving.value = false }
}

async function doPublish(row) {
  if (!confirm(`确认发布「${row.title}」？`)) return
  try { await articleApi.publish(row.id); toast.success('已发布'); loadList() }
  catch(e) { toast.error(e.response?.data?.message || '操作失败') }
}
async function doUnpublish(row) {
  if (!confirm(`确认撤回「${row.title}」？`)) return
  try { await articleApi.unpublish(row.id); toast.success('已撤回'); loadList() }
  catch(e) { toast.error(e.response?.data?.message || '操作失败') }
}
async function doDelete(row) {
  if (!confirm(`确认删除「${row.title}」？此操作不可撤销。`)) return
  try { await articleApi.remove(row.id); toast.success('已删除'); loadList() }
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
.td-title { max-width:300px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;color:var(--color-text-primary) !important; }
.top-badge { color:var(--color-gold);font-size:.75rem; }
.td-actions { display:flex;gap:.4rem;flex-wrap:nowrap; }
.action-btn { padding:4px 10px;border-radius:var(--radius-sm);background:rgba(79,142,247,.1);border:1px solid rgba(79,142,247,.2);color:var(--color-primary);font-size:.78rem;cursor:pointer;transition:all .2s;white-space:nowrap; }
.action-btn:hover { background:rgba(79,142,247,.2); }
.action-btn.danger { background:rgba(248,113,113,.1);border-color:rgba(248,113,113,.2);color:var(--color-danger); }
.action-btn.danger:hover { background:rgba(248,113,113,.2); }
/* Modal */
.modal-backdrop { position:fixed;inset:0;background:rgba(4,10,24,.8);backdrop-filter:blur(8px);z-index:2000;display:flex;align-items:center;justify-content:center;padding:1rem; }
.modal-box { width:100%;max-width:720px;max-height:92vh;overflow-y:auto; }
.modal-header { display:flex;align-items:center;justify-content:space-between;padding:1.25rem 1.5rem;border-bottom:1px solid var(--color-border); }
.modal-header h3 { font-size:1rem;font-weight:600; }
.modal-close { background:none;border:none;font-size:1.1rem;color:var(--color-text-muted);cursor:pointer;transition:color .2s; }
.modal-close:hover { color:var(--color-text-primary); }
.modal-form { padding:1.5rem;display:flex;flex-direction:column; }
.form-row { display:grid;grid-template-columns:1fr 1fr;gap:1rem; }
.form-check-row { margin-bottom:1rem; }
.check-label { display:flex;align-items:center;gap:.5rem;font-size:.875rem;color:var(--color-text-secondary);cursor:pointer; }
.check-label input { accent-color:var(--color-primary); }
.modal-footer { display:flex;gap:.75rem;justify-content:flex-end;margin-top:.5rem; }
</style>
