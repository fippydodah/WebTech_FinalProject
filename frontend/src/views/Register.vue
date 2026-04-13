<template>
  <v-container class="fill-height" fluid>
    <v-row align="center" justify="center">
      <v-col cols="12" sm="8" md="5">
        <v-card class="pa-6">
          <v-card-title>Complete Your Registration</v-card-title>
          <v-card-text v-if="invitation">
            <p class="mb-2">Email: <strong>{{ invitation.email }}</strong></p>
            <p class="mb-4">Role: <strong>{{ invitation.role }}</strong></p>
            <v-form @submit.prevent="submit">
              <v-text-field v-model="firstName" label="First Name" required />
              <v-text-field v-model="middleInitial" label="Middle Initial" maxlength="1" />
              <v-text-field v-model="lastName" label="Last Name" required />
              <v-text-field v-model="password" label="Password" type="password" required minlength="6" />
              <v-alert v-if="error" type="error" class="mb-3">{{ error }}</v-alert>
              <v-btn type="submit" color="primary" block :loading="loading">Register</v-btn>
            </v-form>
          </v-card-text>
          <v-card-text v-else>
            <v-alert type="error">{{ error || 'Loading...' }}</v-alert>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api'

const route = useRoute()
const router = useRouter()
const token = route.query.token
const invitation = ref(null)
const firstName = ref('')
const middleInitial = ref('')
const lastName = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

onMounted(async () => {
  try {
    const { data } = await api.get(`/invitations/accept/${token}`)
    invitation.value = data.data
  } catch (e) {
    error.value = e.response?.data?.message || 'Invalid invitation token'
  }
})

async function submit() {
  loading.value = true
  error.value = ''
  try {
    await api.post(`/invitations/accept/${token}`, {
      firstName: firstName.value,
      middleInitial: middleInitial.value,
      lastName: lastName.value,
      password: password.value
    })
    router.push('/login')
  } catch (e) {
    error.value = e.response?.data?.message || 'Registration failed'
  } finally {
    loading.value = false
  }
}
</script>
