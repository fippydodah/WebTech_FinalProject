<template>
  <v-row>
    <v-col cols="12" md="6">
      <v-card>
        <v-card-title>Profile</v-card-title>
        <v-card-text>
          <v-form @submit.prevent="saveProfile">
            <v-text-field v-model="firstName" label="First Name" />
            <v-text-field v-model="middleInitial" label="Middle Initial" maxlength="1" />
            <v-text-field v-model="lastName" label="Last Name" />
            <v-text-field :model-value="auth.user?.email" label="Email" disabled />
            <v-btn type="submit" color="primary" :loading="profSaving">Save Profile</v-btn>
            <v-alert v-if="profMsg" type="success" class="mt-3">{{ profMsg }}</v-alert>
          </v-form>
        </v-card-text>
      </v-card>
    </v-col>
    <v-col cols="12" md="6">
      <v-card>
        <v-card-title>Change Password</v-card-title>
        <v-card-text>
          <v-form @submit.prevent="changePw">
            <v-text-field v-model="currentPassword" label="Current Password" type="password" />
            <v-text-field v-model="newPassword" label="New Password" type="password" />
            <v-btn type="submit" color="primary" :loading="pwSaving">Change Password</v-btn>
            <v-alert v-if="pwMsg" :type="pwError ? 'error' : 'success'" class="mt-3">{{ pwMsg }}</v-alert>
          </v-form>
        </v-card-text>
      </v-card>
    </v-col>
  </v-row>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const firstName = ref('')
const middleInitial = ref('')
const lastName = ref('')
const profSaving = ref(false)
const profMsg = ref('')

const currentPassword = ref('')
const newPassword = ref('')
const pwSaving = ref(false)
const pwMsg = ref('')
const pwError = ref(false)

onMounted(async () => {
  await auth.refreshMe()
  firstName.value = auth.user?.firstName || ''
  middleInitial.value = auth.user?.middleInitial || ''
  lastName.value = auth.user?.lastName || ''
})

async function saveProfile() {
  profSaving.value = true
  profMsg.value = ''
  try {
    await api.patch('/users/me/profile', {
      firstName: firstName.value, middleInitial: middleInitial.value, lastName: lastName.value
    })
    await auth.refreshMe()
    profMsg.value = 'Saved.'
  } finally {
    profSaving.value = false
  }
}

async function changePw() {
  pwSaving.value = true
  pwMsg.value = ''
  pwError.value = false
  try {
    await api.post('/users/me/password', { currentPassword: currentPassword.value, newPassword: newPassword.value })
    pwMsg.value = 'Password changed.'
    currentPassword.value = ''; newPassword.value = ''
  } catch (e) {
    pwError.value = true
    pwMsg.value = e.response?.data?.message || 'Failed'
  } finally {
    pwSaving.value = false
  }
}
</script>
