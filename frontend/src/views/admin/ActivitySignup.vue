<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <router-link to="/admin/activity" class="btn btn-ghost btn-sm">← 返回活动列表</router-link>
      <h3 style="flex:1;font-size:1rem">活动报名审核</h3>
      <select class="form-control" style="width:120px" v-model="filterStatus" @change="loadList">
        <option value="">全部</option>
        <option value="PENDING">待审核</option>
        <option value="APPROVED">已通过</option>
        <option value="REJECTED">已拒绝</option>
      </select>
    </div>
    <div class="card table-card">
      <table class="admin-table">
        <thead>
          <tr><th>姓名</th><th>学号</th><th>年级班级</th><th>手机</th><th>原因</th><th>公示同意</th><th>状态</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-if="loading"><td colspan="8" class="td-loading">加载中...</td></tr>
          <tr v-else-if="!list.length"><td colspan="8" class="td-empty">暂无报名记录</td></tr>
          <tr v-for="row in list" :key="row.id">
            <td style="font-weight:600;color:var(--color-text-primary)">{{ row.realName }}</td>
            <td>{{ row.schoolNo || '—' }}</td>
            <td>{{ [row.grade, row.className].filter(Boolean).join(' ') || '—' }}</td>
            <td>{{ row.phone }}</td>
            <td class="td-reason">{{ row.reason || '—' }}</td>
            <td><span class="tag" :class="row.agreePublicName?'tag-success':'tag-muted'">{{ row.agreePublicName?'同意':'不同意' }}</span></td>
            <td><span class="tag" :class="statusClass(row.status)">{{ statusLabel(row.status) }}</span></td>
            <td class="td-actions" v-if="row.status==='PENDING'">
              <button class="action-btn success" @click="audit(row,'APPROVED')">通过</button>
              <button class="action-btn danger" @click="audit(row,'REJECTED')">拒绝</button>
            </td>
            <td v-else>
              <span class="td-empty" style="padding:0">{{ row.auditRemark || '—' }}</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <Pagination v-model="page" :total="total" :page-size="15" @update:modelValue="loadList" />

    <!-- 审核备注弹窗 -->
    <div class="modal-backdrop" v-if="auditTarget" @click.self="auditTarget=null">
      <div class="card modal-box" style="max-width:420px;padding:1.5rem">
        <h3 style="margin-bottom:1rem">{{ auditAction==='APPROVED'?'确认通过':'确认拒绝' }}</h3>
        <p style="font-size:.9rem;color:var(--color-text-secondary);margin-bottom:1rem">
          报名人：<strong>{{ auditTarget?.realName }}</strong>
        </p>
        <div class="form-group">
          <label class="form-label">审核备注（可选）</label>
          <textarea class="form-control" v-model="auditRemark" rows="3" placeholder="备注说明..." />
        </div>
        <div class="modal-footer">
          <button class="btn btn-ghost" @click="auditTarget=null">取消</button>
          <button class="btn" :class="auditAction==='APPROVED'?'btn-primary':'btn-danger'" @click="confirmAudit" :disabled="auditSubmitting">
            {{ auditSubmitting?'提交中...':'确认' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import Pagination from '@/components/common/Pagination.vue'
import { activityApi } from '@/api/index.js'
import { useToastStore } from '@/stores/toast'

const route = useRoute()
const toast = useToastStore()
const list = ref([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)
const filterStatus = ref('')
const auditTarget = ref(null)
const auditAction = ref('')
const auditRemark = ref('')
const auditSubmitting = ref(false)

function statusLabel(s) { return { PENDING:'待审核', APPROVED:'已通过', REJECTED:'已拒绝' }[s] || s }
function statusClass(s) { return { PENDING:'tag-warning', APPROVED:'tag-success', REJECTED:'tag-danger' }[s] || 'tag-muted' }

async function loadList() {
  loading.value = true
  try {
    const res = await activityApi.signupList(route.params.id, { page: page.value, size: 15, status: filterStatus.value })
    list.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch { list.value = [] } finally { loading.value = false }
}

function audit(row, action) { auditTarget.value = row; auditAction.value = action; auditRemark.value = '' }

async function confirmAudit() {
  auditSubmitting.value = true
  try {
    await activityApi.auditSignup(route.params.id, auditTarget.value.id, { status: auditAction.value, auditRemark: auditRemark.value })
    toast.success('审核完成')
    auditTarget.value = null
    loadList()
  } catch(e) { toast.error(e.response?.data?.message || '操作失败') }
  finally { auditSubmitting.value = false }
}

onMounted(loadList)
</script>

<style scoped>
.admin-page { display:flex;flex-direction:column;gap:1rem; }
.page-toolbar { display:flex;align-items:center;gap:1rem;flex-wrap:wrap; }
.table-card { overflow-x:auto; }
.admin-table { width:100%;border-collapse:collapse;min-width:800px; }
.admin-table th { padding:.75rem 1rem;text-align:left;font-size:.78rem;font-weight:600;text-transform:uppercase;letter-spacing:.06em;color:var(--color-text-muted);border-bottom:1px solid var(--color-border);background:rgba(255,255,255,.02); }
.admin-table td { padding:.75rem 1rem;font-size:.875rem;color:var(--color-text-secondary);border-bottom:1px solid rgba(255,255,255,.04); }
.admin-table tr:hover td { background:rgba(255,255,255,.02); }
.td-loading,.td-empty { text-align:center;color:var(--color-text-muted);padding:3rem !important; }
.td-reason { max-width:200px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap; }
.td-actions { display:flex;gap:.4rem; }
.action-btn { padding:4px 10px;border-radius:var(--radius-sm);border:1px solid;font-size:.78rem;cursor:pointer;transition:all .2s;white-space:nowrap; }
.action-btn.success { background:rgba(52,211,153,.1);border-color:rgba(52,211,153,.2);color:var(--color-success); }
.action-btn.danger { background:rgba(248,113,113,.1);border-color:rgba(248,113,113,.2);color:var(--color-danger); }
.modal-backdrop { position:fixed;inset:0;background:rgba(4,10,24,.8);backdrop-filter:blur(8px);z-index:2000;display:flex;align-items:center;justify-content:center;padding:1rem; }
.modal-footer { display:flex;gap:.75rem;justify-content:flex-end;margin-top:.75rem; }
.btn-danger { background:linear-gradient(135deg,#f87171,#dc2626);color:#fff; }
</style>
