<template>
  <v-card>
    <v-card-title>Invite Users</v-card-title>
    <v-card-text>
      <v-form @submit.prevent="send">
        <v-select v-model="role" :items="['STUDENT', 'INSTRUCTOR', 'ADMIN']" label="Role" class="mb-2" />
        <v-select
          v-model="sectionId"
          :items="sections"
          item-title="name"
          item-value="id"
          label="Section (optional — assigns students on registration)"
          clearable
          class="mb-2"
        />
        <v-textarea
          v-model="emailsRaw"
          label="Email addresses (separate multiple with semicolons)"
          hint="e.g. alice@tcu.edu; bob@tcu.edu; carol@tcu.edu"
          rows="4"
          :error-messages="parseError"
          @blur="parseEmails"
        />
        <div v-if="parsed.length" class="mb-3">
          <v-chip v-for="e in parsed" :key="e" class="mr-1 mb-1" color="primary" variant="outlined">{{ e }}</v-chip>
          <p class="text-caption mt-1">{{ parsed.length }} email(s) will be invited</p>
        </div>
        <v-btn type="submit" color="primary" :loading="sending" :disabled="!parsed.length">
          Send {{ parsed.length > 1 ? parsed.length + ' Invitations' : 'Invitation' }}
        </v-btn>
      </v-form>

      <v-alert v-if="results.length" type="success" class="mt-4">
        <p class="font-weight-bold mb-2">Invitations sent:</p>
        <div v-for="r in results" :key="r.email" class="mb-1">
          <strong>{{ r.email }}</strong> —
          <code>{{ baseUrl }}/register?token={{ r.token }}</code>
        </div>
      </v-alert>
      <v-alert v-if="errors.length" type="error" class="mt-3">
        <p class="font-weight-bold mb-1">Failed:</p>
        <div v-for="e in errors" :key="e">{{ e }}</div>
      </v-alert>
    </v-card-text>
  </v-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '../api'

const role = ref('STUDENT')
const sectionId = ref(null)
const sections = ref([])
const emailsRaw = ref('')
const parsed = ref([])
const parseError = ref('')
const sending = ref(false)
const results = ref([])
const errors = ref([])

const baseUrl = computed(() => window.location.origin)

onMounted(async () => {
  const { data } = await api.get('/sections')
  sections.value = data.data
})

function parseEmails() {
  parseError.value = ''
  if (!emailsRaw.value.trim()) { parsed.value = []; return }

  // Split on semicolons, trim whitespace, filter empties
  const parts = emailsRaw.value.split(';').map(s => s.trim()).filter(Boolean)
  const invalid = parts.filter(e => !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(e))
  if (invalid.length) {
    parseError.value = `Invalid email(s): ${invalid.join(', ')}`
    parsed.value = []
  } else {
    parsed.value = [...new Set(parts)] // deduplicate
  }
}

async function send() {
  parseEmails()
  if (!parsed.value.length || parseError.value) return
  sending.value = true
  results.value = []
  errors.value = []
  for (const email of parsed.value) {
    try {
      const { data } = await api.post('/invitations', {
        email,
        role: role.value,
        sectionId: sectionId.value
      })
      results.value.push({ email, token: data.data.token })
    } catch (e) {
      errors.value.push(`${email}: ${e.response?.data?.message || 'Failed'}`)
    }
  }
  emailsRaw.value = ''
  parsed.value = []
  sending.value = false
}
</script>
