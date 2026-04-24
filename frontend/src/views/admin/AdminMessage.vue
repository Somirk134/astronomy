<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <select class="form-control" style="width:150px" v-model="filterStatus" @change="loadList">
          <option value="">全部状态</option>
          <option value="PENDING">待审核</option>
          <option value="PUBLISHED">已通过</option>
          <option value="REJECTED">已拒绝</option>
        </select>
        <select class="form-control" style="width:150px" v-model="filterType" @change="loadList">
          <option value="">全部类型</option>
          <option value="QUESTION">提问</option>
          <option value="SUGGESTION">建议</option>
          <option value="PRAISE">表白</option>
          <option value="OTHER">其他</option>
        </select>
      </div>
    </div>
    <div class="messages-list">
      <div class="card msg-item" v-if="loading"><div class="skeleton" style="height:80px;border-radius:12px"/></div>
      <div v-else-if="!list.length" class="td-empty">暂无留言</div>
      <div class="card msg-item" v-for="row in list" :key="row.id">
        <div class="msg-top">
          <div class="msg-user">
            <div class="user-avatar-sm">{{ row.nickname?.[0]?.toUpperCase() }}</div>
            <strong>{{ row.nickname }}</strong>
            <span class="tag" :class="typeClass(row.messageType)">{{ typeLabel(row.messageType) }}</span>
            <span class="msg-time">{{ fmtDate(row.createdAt) }}</span>
          </div>
          <div class="msg-actions">
            <span class="tag" :class="statusClass(row.status)">{{ statusLabel(row.status) }}</span>
            <button class="action-btn" v-if="row.status==='PENDING'" @click="approve(row)">通过</button>
            <button class="action-btn danger" v-if="row.status==='PENDING'" @click="reject(row)">拒绝</button>
            <button class="action-btn" @click="openReply(row)">{{ row.replyContent?'修改回复':'回复' }}</button>
          </div>
        </div>
        <p class="msg-content">{{ row.content }}</p>
        <div class="msg-reply" v-if="row.replyContent">
          <span>官方回复：</span>{{ row.replyContent }}
        </div>
        <div class="msg-contact" v-if="row.contact">
          联系方式：{{ row.contact }}
        </div>
      </div>
    </div>
    <Pagination v-model="page" :total="total" :page-size="pageSize" @update:modelValue="loadList" />

    <!-- 回复弹窗 -->
    <div class="modal-backdrop" v-if="replyTarget" @click.self="replyTarget=null">
      <div class="card modal-box" style="max-width:480px;padding:1.5rem">
        <h3 style="margin-bottom:1rem">回复留言</h3>
        <p style="font-size:.85rem;color:var(--color-text-muted);margin-bottom:.75rem">{{ replyTarget.content }}</p>
        <div class="form-group">
          <label class="form-label">回复内容</label>
          <textarea class="form-control" v-model="replyContent" rows="4" placeholder="填写回复..." />
        </div>
        <div class="modal-footer">
          <button class="btn btn-ghost" @click="replyTarget=null">取消</button>
          <button class="btn btn-primary" @click="submitReply" :disabled="replying">{{ replying?'提交中...':'提交回复' }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Pagination from '@/components/common/Pagination.vue'
import { messageApi } from '@/api/index.js'
import { useToastStore } from '@/stores/toast'

const toast = useToastStore()
const list = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = 12
const total = ref(0)
const filterStatus = ref('')
const filterType = ref('')
const replyTarget = ref(null)
const replyContent = ref('')
const replying = ref(false)

const types = { QUESTION:'提问', SUGGESTION:'建议', PRAISE:'表白', OTHER:'其他' }
function typeLabel(v) { return types[v] || v }
function typeClass(v) { return { QUESTION:'tag-primary', SUGGESTION:'tag-warning', PRAISE:'tag-danger', OTHER:'tag-muted' }[v] || 'tag-muted' }
function statusLabel(s) { return { PENDING:'待审核', APPROVED:'已显示', PUBLISHED:'已显示', REJECTED:'已拒绝' }[s] || s }
function statusClass(s) { return { PENDING:'tag-warning', APPROVED:'tag-success', PUBLISHED:'tag-success', REJECTED:'tag-danger' }[s] || 'tag-muted' }
function fmtDate(d) { return d ? new Date(d).toLocaleDateString('zh-CN',{month:'short',day:'numeric'}) : '' }

async function loadList() {
  loading.value = true
  try {
    const res = await messageApi.adminList({ page: page.value, size: pageSize, status: filterStatus.value, messageType: filterType.value })
    list.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch { list.value = [] } finally { loading.value = false }
}

async function approve(row) {
  try { await messageApi.updateStatus(row.id, 'PUBLISHED'); toast.success('已通过'); loadList() }
  catch(e) { toast.error(e.response?.data?.message || '操作失败') }
}
async function reject(row) {
  try { await messageApi.updateStatus(row.id, 'REJECTED'); toast.success('已拒绝'); loadList() }
  catch(e) { toast.error(e.response?.data?.message || '操作失败') }
}
function openReply(row) { replyTarget.value = row; replyContent.value = row.replyContent || '' }
async function submitReply() {
  replying.value = true
  try {
    await messageApi.reply(replyTarget.value.id, { replyContent: replyContent.value })
    toast.success('回复成功'); replyTarget.value = null; loadList()
  } catch(e) { toast.error(e.response?.data?.message || '操作失败') }
  finally { replying.value = false }
}
onMounted(loadList)
</script>

<style scoped>
.admin-page { display:flex;flex-direction:column;gap:1rem; }
.page-toolbar { display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap; }
.toolbar-left { display:flex;gap:.5rem; }
.messages-list { display:flex;flex-direction:column;gap:.75rem; }
.msg-item { padding:1.25rem 1.5rem; }
.msg-top { display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:.75rem;margin-bottom:.75rem; }
.msg-user { display:flex;align-items:center;gap:.6rem; }
.user-avatar-sm { width:28px;height:28px;border-radius:50%;background:linear-gradient(135deg,var(--color-primary),var(--color-accent));display:flex;align-items:center;justify-content:center;font-size:.75rem;font-weight:700;color:#fff;flex-shrink:0; }
.msg-time { font-size:.75rem;color:var(--color-text-muted);margin-left:.25rem; }
.msg-actions { display:flex;align-items:center;gap:.5rem; }
.action-btn { padding:4px 10px;border-radius:var(--radius-sm);background:rgba(79,142,247,.1);border:1px solid rgba(79,142,247,.2);color:var(--color-primary);font-size:.78rem;cursor:pointer;transition:all .2s;white-space:nowrap; }
.action-btn.danger { background:rgba(248,113,113,.1);border-color:rgba(248,113,113,.2);color:var(--color-danger); }
.msg-content { font-size:.9rem;color:var(--color-text-secondary);line-height:1.7;margin-bottom:.5rem; }
.msg-reply { font-size:.82rem;color:var(--color-primary);padding:.5rem .75rem;background:rgba(79,142,247,.06);border-left:2px solid var(--color-primary);border-radius:0 6px 6px 0; }
.msg-contact { font-size:.78rem;color:var(--color-text-muted);margin-top:.35rem; }
.td-empty { text-align:center;color:var(--color-text-muted);padding:3rem; }
.modal-backdrop { position:fixed;inset:0;background:rgba(4,10,24,.8);backdrop-filter:blur(8px);z-index:2000;display:flex;align-items:center;justify-content:center;padding:1rem; }
.modal-footer { display:flex;gap:.75rem;justify-content:flex-end;margin-top:.75rem; }
</style>
