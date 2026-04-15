<template>
  <div class="tcu-login-bg fill-height d-flex align-center justify-center">
    <v-col cols="12" sm="8" md="4" lg="3">
      <!-- TCU Header -->
      <div class="text-center mb-6">
        <v-icon icon="mdi-frog" size="72" color="white" class="mb-3" />
        <div class="text-white text-h5 font-weight-bold">Texas Christian University</div>
        <div class="text-white opacity-70 text-body-2">Horned Frogs Senior Design</div>
      </div>

      <v-card rounded="xl" elevation="8" class="pa-2">
        <v-card-title class="text-center pt-6 pb-0">
          <span class="text-h5 font-weight-bold text-primary">Project Pulse</span>
        </v-card-title>
        <v-card-subtitle class="text-center mb-4">Peer Evaluation Portal</v-card-subtitle>

        <v-card-text>
          <v-form @submit.prevent="submit">
            <v-text-field
              v-model="email"
              label="TCU Email"
              type="email"
              prepend-inner-icon="mdi-email-outline"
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
              class="mb-4"
            />
            <v-alert v-if="error" type="error" variant="tonal" class="mb-4" rounded="lg">{{ error }}</v-alert>
            <v-btn
              type="submit"
              color="primary"
              block
              size="large"
              rounded="lg"
              :loading="loading"
              prepend-icon="mdi-login"
            >
              Sign In
            </v-btn>
          </v-form>
        </v-card-text>
      </v-card>

      <div class="text-center mt-4 text-white opacity-60 text-caption">
        © Texas Christian University · Fort Worth, TX
      </div>
    </v-col>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)
const auth = useAuthStore()
const router = useRouter()

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await auth.login(email.value, password.value)
    router.push('/dashboard')
  } catch (e) {
    error.value = e.response?.data?.message || 'Login failed'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.tcu-login-bg {
  min-height: 100vh;
  background: linear-gradient(145deg, #4D1979 0%, #3A1258 50%, #2A0D3E 100%);
}
</style>
