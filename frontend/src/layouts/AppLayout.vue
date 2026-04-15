<template>
  <v-app>
    <v-app-bar color="primary" elevation="2">
      <template #prepend>
        <v-icon icon="mdi-frog" size="28" class="ml-2 text-white" />
      </template>
      <v-app-bar-title>
        <span class="font-weight-bold">Project Pulse</span>
        <span class="text-white opacity-70 text-body-2 ml-2 d-none d-sm-inline">| TCU Senior Design</span>
      </v-app-bar-title>
      <v-spacer />
      <span class="text-white mr-2 text-body-2 d-none d-md-inline" v-if="auth.user">
        {{ auth.user.firstName }} {{ auth.user.lastName }}
        <v-chip size="x-small" color="white" variant="outlined" class="ml-1">{{ auth.role }}</v-chip>
      </span>
      <v-btn icon="mdi-logout" color="white" variant="text" @click="logout" title="Sign out" />
    </v-app-bar>

    <v-navigation-drawer permanent>
      <!-- TCU Branding Header -->
      <div class="tcu-drawer-header d-flex flex-column align-center justify-center py-5">
        <v-icon icon="mdi-frog" size="48" color="white" class="mb-2" />
        <div class="text-white font-weight-bold text-body-1">TCU Horned Frogs</div>
        <div class="text-white opacity-70 text-caption">Senior Design Portal</div>
      </div>

      <v-divider />

      <v-list density="compact" nav class="mt-1">
        <v-list-item to="/dashboard" prepend-icon="mdi-view-dashboard" title="Dashboard" rounded="lg" />
        <v-list-item to="/profile" prepend-icon="mdi-account" title="Profile" rounded="lg" />
        <v-divider class="my-2" />
        <template v-if="auth.isAdmin">
          <v-list-subheader class="text-primary font-weight-bold">Admin</v-list-subheader>
          <v-list-item to="/users" prepend-icon="mdi-account-group" title="Users" rounded="lg" />
          <v-list-item to="/invitations" prepend-icon="mdi-email-plus" title="Invitations" rounded="lg" />
          <v-list-item to="/rubrics" prepend-icon="mdi-clipboard-list" title="Rubrics" rounded="lg" />
        </template>
        <v-list-item v-if="auth.isAdmin || auth.isInstructor" to="/sections" prepend-icon="mdi-school" title="Sections" rounded="lg" />
        <v-divider class="my-2" />
        <v-list-subheader class="text-primary font-weight-bold">My Work</v-list-subheader>
        <v-list-item to="/teams" prepend-icon="mdi-account-multiple" title="Teams" rounded="lg" />
        <v-list-item to="/wars" prepend-icon="mdi-file-document-edit" title="Weekly Reports" rounded="lg" />
        <v-list-item to="/evaluations" prepend-icon="mdi-star-check" title="Peer Evaluations" rounded="lg" />
        <v-list-item v-if="auth.isAdmin || auth.isInstructor" to="/reports" prepend-icon="mdi-chart-bar" title="Reports" rounded="lg" />
      </v-list>

      <template #append>
        <div class="tcu-drawer-footer text-center py-2 text-caption opacity-60">
          Texas Christian University
        </div>
      </template>
    </v-navigation-drawer>

    <v-main>
      <v-container fluid>
        <router-view />
      </v-container>
    </v-main>
  </v-app>
</template>

<script setup>
import { useAuthStore } from '../stores/auth'
import { useRouter } from 'vue-router'

const auth = useAuthStore()
const router = useRouter()

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.tcu-drawer-header {
  background: linear-gradient(160deg, #4D1979 0%, #3A1258 100%);
  min-height: 120px;
}

.tcu-drawer-footer {
  border-top: 1px solid rgba(77, 25, 121, 0.15);
  color: #4D1979;
}
</style>
