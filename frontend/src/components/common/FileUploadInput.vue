<template>
  <div class="upload-input">
    <input
      class="form-control"
      :value="modelValue"
      :required="required"
      :placeholder="placeholder"
      @input="emit('update:modelValue', $event.target.value)"
    />
    <label class="upload-button" :class="{ disabled: uploading }">
      {{ uploading ? '上传中...' : buttonText }}
      <input
        type="file"
        :accept="accept"
        :disabled="uploading"
        @change="handleChange"
      />
    </label>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { fileApi } from '@/api/index.js'
import { useToastStore } from '@/stores/toast'

const props = defineProps({
  modelValue: { type: String, default: '' },
  placeholder: { type: String, default: '上传后自动填入地址，也可手动粘贴' },
  accept: { type: String, default: '*/*' },
  bizType: { type: String, default: 'common' },
  buttonText: { type: String, default: '上传文件' },
  successMessage: { type: String, default: '上传成功' },
  required: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue', 'uploaded'])
const toast = useToastStore()
const uploading = ref(false)

async function handleChange(event) {
  const file = event.target.files?.[0]
  if (!file) return

  uploading.value = true
  try {
    const res = await fileApi.upload(file, props.bizType)
    const fileInfo = res.data
    if (!fileInfo?.url) {
      throw new Error('上传响应缺少文件地址')
    }
    emit('update:modelValue', fileInfo.url)
    emit('uploaded', fileInfo)
    toast.success(props.successMessage)
  } catch (e) {
    toast.error(e.response?.data?.message || e.message || '上传失败')
  } finally {
    uploading.value = false
    event.target.value = ''
  }
}
</script>

<style scoped>
.upload-input {
  display: flex;
  align-items: stretch;
  gap: .5rem;
}

.upload-input .form-control {
  min-width: 0;
}

.upload-button {
  min-width: 96px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0 .8rem;
  border: 1px solid rgba(79,142,247,.28);
  border-radius: var(--radius-md);
  background: rgba(79,142,247,.1);
  color: var(--color-primary);
  font-size: .85rem;
  white-space: nowrap;
  cursor: pointer;
  transition: background .2s, opacity .2s;
}

.upload-button:hover {
  background: rgba(79,142,247,.18);
}

.upload-button.disabled {
  opacity: .58;
  cursor: not-allowed;
}

.upload-button input {
  display: none;
}

@media(max-width:640px) {
  .upload-input {
    flex-direction: column;
  }

  .upload-button {
    min-height: 40px;
  }
}
</style>
