<template>
  <v-card>
    <v-card-title>Invite Users</v-card-title>
    <v-card-text>
      <v-form @submit.prevent="openPreview">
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
        <v-btn type="submit" color="primary" :disabled="!parsed.length">
          Preview &amp; Confirm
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

  <!-- Preview / confirm dialog (UC-11 step 5–7, extension 6a) -->
  <v-dialog v-model="previewDialog" max-width="640" persistent>
    <v-card>
      <v-card-title>Preview Invitation</v-card-title>
      <v-card-text>
        <p class="mb-3">
          <strong>{{ parsed.length }}</strong> invitation email{{ parsed.length !== 1 ? 's' : '' }} will be sent.
        </p>

        <v-text-field
          :model-value="emailSubject"
          label="Subject"
          readonly
          variant="outlined"
          density="compact"
          class="mb-3"
        />

        <v-textarea
          v-model="emailBody"
          label="Email body (you may personalize this)"
          rows="12"
          variant="outlined"
          hint="Keep [Registration link] where you want the unique sign-up URL to appear."
          persistent-hint
        />
      </v-card-text>
      <v-card-actions>
        <v-spacer />
        <v-btn @click="previewDialog = false">Back</v-btn>
        <v-btn color="primary" :loading="sending" @click="send">
          Send {{ parsed.length > 1 ? parsed.length + ' Invitations' : 'Invitation' }}
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const role = ref('STUDENT')
const sectionId = ref(null)
const sections = ref([])
const emailsRaw = ref('')
const parsed = ref([])
const parseError = ref('')
const sending = ref(false)
const results = ref([])
const errors = ref([])
const previewDialog = ref(false)
const emailBody = ref('')

const baseUrl = computed(() => window.location.origin)

const emailSubject = 'Welcome to The Peer Evaluation Tool - Complete Your Registration'

const adminName = computed(() => {
  const u = auth.user
  if (!u) return 'The Administrator'
  return [u.firstName, u.lastName].filter(Boolean).join(' ') || 'The Administrator'
})

const adminEmail = computed(() => auth.user?.email ?? '')

const defaultBody = computed(() =>
  `Hello,\n\n${adminName.value} has invited you to join The Peer Evaluation Tool. ` +
  `To complete your registration, please use the link below:\n\n[Registration link]\n\n` +
  `If you have any questions or need assistance, feel free to contact ${adminEmail.value} or our team directly.\n\n` +
  `Please note: This email is not monitored, so do not reply directly to this message.\n\n` +
  `Best regards,\nPeer Evaluation Tool Team`
)

onMounted(async () => {
  const { data } = await api.get('/sections')
  sections.value = data.data
})

function parseEmails() {
  parseError.value = ''
  if (!emailsRaw.value.trim()) { parsed.value = []; return }
  const parts = emailsRaw.value.split(';').map(s => s.trim()).filter(Boolean)
  const invalid = parts.filter(e => !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(e))
  if (invalid.length) {
    parseError.value = `Invalid email(s): ${invalid.join(', ')}`
    parsed.value = []
  } else {
    parsed.value = [...new Set(parts)]
  }
}

function openPreview() {
  parseEmails()
  if (!parsed.value.length || parseError.value) return
  emailBody.value = defaultBody.value  // reset to default each time
  previewDialog.value = true
}

async function send() {
  sending.value = true
  results.value = []
  errors.value = []
  for (const email of parsed.value) {
    try {
      const { data } = await api.post('/invitations', {
        email,
        role: role.value,
        sectionId: sectionId.value,
        bodyTemplate: emailBody.value
      })
      results.value.push({ email, token: data.data.token })
    } catch (e) {
      errors.value.push(`${email}: ${e.response?.data?.message || 'Failed'}`)
    }
  }
  emailsRaw.value = ''
  parsed.value = []
  previewDialog.value = false
  sending.value = false
}
</script>
