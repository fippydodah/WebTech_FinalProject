<template>
  <div class="tcu-login-bg fill-height d-flex align-center justify-center">
    <v-col cols="12" sm="9" md="5" lg="4">
      <!-- TCU Header -->
      <div class="text-center mb-6">
        <v-icon icon="mdi-frog" size="64" color="white" class="mb-3" />
        <div class="text-white text-h5 font-weight-bold">Texas Christian University</div>
        <div class="text-white opacity-70 text-body-2">Horned Frogs Senior Design</div>
      </div>

      <v-card rounded="xl" elevation="8" class="pa-2">
        <v-card-title class="text-center pt-6 pb-0">
          <span class="text-h5 font-weight-bold text-primary">Create Your Account</span>
        </v-card-title>
        <v-card-subtitle class="text-center mb-2">Complete your invitation to join Project Pulse</v-card-subtitle>

        <v-card-text v-if="invitation">
          <v-alert type="info" variant="tonal" color="primary" rounded="lg" class="mb-4" density="compact">
            <strong>{{ invitation.email }}</strong> · Role: <strong>{{ invitation.role }}</strong>
          </v-alert>
          <v-form @submit.prevent="submit">
            <v-row dense>
              <v-col cols="8">
                <v-text-field
                  v-model="firstName"
                  label="First Name"
                  prepend-inner-icon="mdi-account-outline"
                  variant="outlined"
                  color="primary"
                  required
                />
              </v-col>
              <v-col cols="4">
                <v-text-field
                  v-model="middleInitial"
                  label="M.I."
                  variant="outlined"
                  color="primary"
                  maxlength="1"
                />
              </v-col>
            </v-row>
            <v-text-field
              v-model="lastName"
              label="Last Name"
              prepend-inner-icon="mdi-account-outline"
              variant="outlined"
              color="primary"
              required
              class="mb-2"
            />
            <v-text-field
              v-model="password"
              label="Password"
              type="password"
              prepend-inner-icon="mdi-lock-outline"
              variant="outlined"
              color="primary"
              required
              minlength="6"
              class="mb-2"
            />
            <v-text-field
              v-model="confirmPassword"
              label="Confirm Password"
              type="password"
              prepend-inner-icon="mdi-lock-check-outline"
              variant="outlined"
              color="primary"
              required
              class="mb-4"
            />
            <v-alert v-if="success" type="success" variant="tonal" class="mb-4" rounded="lg">Account created! Redirecting to login…</v-alert>
    <v-alert v-if="error" type="error" variant="tonal" class="mb-4" rounded="lg">{{ error }}</v-alert>
            <v-btn
              type="submit"
              color="primary"
              block
              size="large"
              rounded="lg"
              :loading="loading"
              prepend-icon="mdi-account-check"
            >
              Register
            </v-btn>
          </v-form>
        </v-card-text>

        <v-card-text v-else>
          <v-alert type="error" variant="tonal" rounded="lg">{{ error || 'Loading invitation...' }}</v-alert>
        </v-card-text>
      </v-card>

      <div class="text-center mt-4 text-white opacity-60 text-caption">
        © Texas Christian University · Fort Worth, TX
      </div>
    </v-col>
  </div>
</template>

<style scoped>
.tcu-login-bg {
  min-height: 100vh;
  background: linear-gradient(145deg, #4D1979 0%, #3A1258 50%, #2A0D3E 100%);
}
</style>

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
const confirmPassword = ref('')
const error = ref('')
const loading = ref(false)
const success = ref(false)

onMounted(async () => {
  try {
    const { data } = await api.get(`/invitations/accept/${token}`)
    invitation.value = data.data
  } catch (e) {
    const msg = e.response?.data?.message || ''
    // UC-30 Extension 2a: if already accepted, alert and redirect to login
    if (msg.toLowerCase().includes('already accepted')) {
      error.value = 'You have already set up your account. Redirecting to login…'
      setTimeout(() => router.push('/login'), 2500)
    } else {
      error.value = msg || 'Invalid invitation token'
    }
  }
})

async function submit() {
  // UC-30: reenter password must match
  if (password.value !== confirmPassword.value) {
    error.value = 'Passwords do not match'
    return
  }
  loading.value = true
  error.value = ''
  try {
    await api.post(`/invitations/accept/${token}`, {
      firstName: firstName.value,
      middleInitial: middleInitial.value,
      lastName: lastName.value,
      password: password.value
    })
    success.value = true
    setTimeout(() => router.push('/login'), 1500)
  } catch (e) {
    error.value = e.response?.data?.message || 'Registration failed'
  } finally {
    loading.value = false
  }
}
</script>
