<template>
  <svg
    class="line-icon"
    :width="size"
    :height="size"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    stroke-width="1.8"
    stroke-linecap="round"
    stroke-linejoin="round"
    aria-hidden="true"
    v-html="markup"
  />
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  name: { type: String, required: true },
  size: { type: [Number, String], default: 20 }
})

const icons = {
  'arrow-left': '<path d="M19 12H5"/><path d="m12 19-7-7 7-7"/>',
  'arrow-right': '<path d="M5 12h14"/><path d="m12 5 7 7-7 7"/>',
  award: '<path d="M15.5 10.5a5 5 0 1 0-7 0"/><path d="m8 14-1 7 5-3 5 3-1-7"/>',
  book: '<path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H20v16H6.5A2.5 2.5 0 0 1 4 16.5v-11Z"/><path d="M4 16.5A2.5 2.5 0 0 1 6.5 14H20"/><path d="M8 7h7"/>',
  calendar: '<path d="M7 3v4"/><path d="M17 3v4"/><path d="M4 8h16"/><path d="M5 5h14a1 1 0 0 1 1 1v13a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1Z"/>',
  camera: '<path d="M4 8a2 2 0 0 1 2-2h2l1.4-2h5.2L16 6h2a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V8Z"/><path d="M15.5 12.5a3.5 3.5 0 1 1-7 0 3.5 3.5 0 0 1 7 0Z"/>',
  check: '<path d="m5 12 4 4L19 6"/>',
  clipboard: '<path d="M9 4h6l1 2h3v15H5V6h3l1-2Z"/><path d="M9 10h6"/><path d="M9 14h6"/><path d="M9 18h4"/>',
  close: '<path d="M6 6l12 12"/><path d="M18 6 6 18"/>',
  department: '<path d="M4 5h7v6H4V5Z"/><path d="M13 5h7v6h-7V5Z"/><path d="M4 13h7v6H4v-6Z"/><path d="M13 13h7v6h-7v-6Z"/>',
  download: '<path d="M12 3v11"/><path d="m7 10 5 5 5-5"/><path d="M5 21h14"/>',
  eye: '<path d="M2.5 12s3.5-6 9.5-6 9.5 6 9.5 6-3.5 6-9.5 6-9.5-6-9.5-6Z"/><path d="M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z"/>',
  image: '<path d="M5 5h14v14H5V5Z"/><path d="m5 16 4-4 3 3 2-2 5 5"/><path d="M15.5 9.5h.01"/>',
  info: '<path d="M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z"/><path d="M12 11v5"/><path d="M12 8h.01"/>',
  location: '<path d="M19 10c0 5-7 11-7 11S5 15 5 10a7 7 0 1 1 14 0Z"/><path d="M14.5 10a2.5 2.5 0 1 1-5 0 2.5 2.5 0 0 1 5 0Z"/>',
  lock: '<path d="M7 11V8a5 5 0 0 1 10 0v3"/><path d="M6 11h12v10H6V11Z"/><path d="M12 15v2"/>',
  mail: '<path d="M4 6h16v12H4V6Z"/><path d="m4 7 8 6 8-6"/>',
  megaphone: '<path d="M4 13h3l9 4V7L7 11H4v2Z"/><path d="M7 13l1 5h3"/><path d="M19 9a4 4 0 0 1 0 6"/>',
  message: '<path d="M5 5h14v10H8l-4 4V6a1 1 0 0 1 1-1Z"/><path d="M8 9h8"/><path d="M8 12h5"/>',
  moon: '<path d="M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5Z"/>',
  orbit: '<path d="M21 12c0 2-4 3.7-9 3.7S3 14 3 12s4-3.7 9-3.7 9 1.7 9 3.7Z"/><path d="M12 3c2 0 3.7 4 3.7 9S14 21 12 21 8.3 17 8.3 12 10 3 12 3Z"/><path d="M13.5 12a1.5 1.5 0 1 1-3 0 1.5 1.5 0 0 1 3 0Z"/>',
  phone: '<path d="M8 3h8a1 1 0 0 1 1 1v16a1 1 0 0 1-1 1H8a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1Z"/><path d="M11 18h2"/>',
  planet: '<path d="M18 12a6 6 0 1 1-12 0 6 6 0 0 1 12 0Z"/><path d="M3 14c3 1.2 7.2 1.1 11-.2 3.8-1.3 6.6-3.4 6.2-4.8-.2-.8-1.3-1.3-2.9-1.5"/><path d="M6.7 16.5c-1.7 0-2.9-.4-3.2-1.2-.2-.5 0-1 .5-1.6"/>',
  send: '<path d="m21 3-7 18-4-8-8-4 19-6Z"/><path d="m10 13 5-5"/>',
  star: '<path d="m12 3 2.6 5.6 6.1.7-4.5 4.2 1.2 6-5.4-3-5.4 3 1.2-6-4.5-4.2 6.1-.7L12 3Z"/>',
  sun: '<path d="M16 12a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z"/><path d="M12 2v2"/><path d="M12 20v2"/><path d="m4.9 4.9 1.4 1.4"/><path d="m17.7 17.7 1.4 1.4"/><path d="M2 12h2"/><path d="M20 12h2"/><path d="m4.9 19.1 1.4-1.4"/><path d="m17.7 6.3 1.4-1.4"/>',
  telescope: '<path d="M6 20 11 10"/><path d="m9 19 3-6 3 1-3 6"/><path d="m8 9 8-4 2 4-8 4-2-4Z"/><path d="m17 5 2-1 2 4-2 1"/><path d="M4 20h14"/>',
  target: '<path d="M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z"/><path d="M17 12a5 5 0 1 1-10 0 5 5 0 0 1 10 0Z"/><path d="M13.5 12a1.5 1.5 0 1 1-3 0 1.5 1.5 0 0 1 3 0Z"/>',
  user: '<path d="M16 8a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z"/><path d="M4 21a8 8 0 0 1 16 0"/>',
  users: '<path d="M15 8a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z"/><path d="M3 21a8 8 0 0 1 16 0"/><path d="M18 9.5a3 3 0 0 1 0 5"/><path d="M21 21a6 6 0 0 0-3-5.2"/>',
  wallet: '<path d="M4 7h15a1 1 0 0 1 1 1v11H5a2 2 0 0 1-2-2V6a2 2 0 0 0 2 2h15"/><path d="M16 13h4"/>'
}

const markup = computed(() => icons[props.name] || icons.info)
</script>

<style scoped>
.line-icon {
  display: inline-block;
  flex-shrink: 0;
  vertical-align: middle;
}
</style>
