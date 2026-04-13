<template>
  <v-card>
    <v-card-title>Invite a User</v-card-title>
    <v-card-text>
      <v-form @submit.prevent="send">
        <v-text-field v-model="email" label="Email" type="email" />
        <v-select v-model="role" :items="['STUDENT', 'INSTRUCTOR', 'ADMIN']" label="Role" />
        <v-select v-model="sectionId" :items="sections" item-title="name" item-value="id" label="Section (optional)" clearable />
        <v-btn type="submit" color="primary" :loading="sending">Send Invitation</v-btn>
        <v-alert v-if="lastToken" type="success" class="mt-3">
          Invitation created. Token: <code>{{ lastToken }}</code><br>
          Share link: <code>{{ link }}</code>
        </v-alert>
      </v-form>
    </v-card-text>
  </v-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '../api'

const email = ref('')
const role = ref('STUDENT')
const sectionId = ref(null)
const sections = ref([])
const sending = ref(false)
const lastToken = ref('')

const link = computed(() => `${window.location.origin}/register?token=${lastToken.value}`)

onMounted(async () => {
  const { data } = await api.get('/sections')
  sections.value = data.data
})

async function send() {
  sending.value = true
  try {
    const { data } = await api.post('/invitations', { email: email.value, role: role.value, sectionId: sectionId.value })
    lastToken.value = data.data.token
    email.value = ''
  } finally {
    sending.value = false
  }
}
</script>
