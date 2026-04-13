<template>
  <v-app>
    <v-app-bar color="primary" density="comfortable">
      <v-app-bar-title>Project Pulse</v-app-bar-title>
      <v-spacer />
      <span class="text-white mr-4" v-if="auth.user">{{ auth.user.firstName }} {{ auth.user.lastName }} ({{ auth.role }})</span>
      <v-btn icon="mdi-logout" @click="logout" />
    </v-app-bar>

    <v-navigation-drawer permanent>
      <v-list density="compact" nav>
        <v-list-item to="/dashboard" prepend-icon="mdi-view-dashboard" title="Dashboard" />
        <v-list-item to="/profile" prepend-icon="mdi-account" title="Profile" />
        <v-divider class="my-2" />
        <template v-if="auth.isAdmin">
          <v-list-subheader>Admin</v-list-subheader>
          <v-list-item to="/users" prepend-icon="mdi-account-group" title="Users" />
          <v-list-item to="/invitations" prepend-icon="mdi-email-plus" title="Invitations" />
          <v-list-item to="/rubrics" prepend-icon="mdi-clipboard-list" title="Rubrics" />
        </template>
        <v-list-item v-if="auth.isAdmin || auth.isInstructor" to="/sections" prepend-icon="mdi-school" title="Sections" />
        <v-list-item to="/teams" prepend-icon="mdi-account-multiple" title="Teams" />
        <v-list-item to="/wars" prepend-icon="mdi-file-document-edit" title="Weekly Reports" />
        <v-list-item to="/evaluations" prepend-icon="mdi-star-check" title="Peer Evaluations" />
        <v-list-item v-if="auth.isAdmin || auth.isInstructor" to="/reports" prepend-icon="mdi-chart-bar" title="Reports" />
      </v-list>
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
