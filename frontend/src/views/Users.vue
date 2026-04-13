<template>
  <v-card>
    <v-card-title>Users</v-card-title>
    <v-card-text>
      <v-select v-model="roleFilter" :items="roleOptions" label="Filter by role" clearable @update:modelValue="load" />
      <v-data-table :headers="headers" :items="users">
        <template #item.actions="{ item }">
          <v-btn size="small" @click="toggleActive(item)">{{ item.active ? 'Deactivate' : 'Activate' }}</v-btn>
          <v-btn size="small" color="error" class="ml-2" @click="del(item)">Delete</v-btn>
        </template>
      </v-data-table>
    </v-card-text>
  </v-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const users = ref([])
const roleFilter = ref(null)
const roleOptions = ['ADMIN', 'INSTRUCTOR', 'STUDENT']
const headers = [
  { title: 'Name', key: 'firstName', value: (i) => `${i.firstName || ''} ${i.lastName || ''}` },
  { title: 'Email', key: 'email' },
  { title: 'Role', key: 'role' },
  { title: 'Section', key: 'sectionName' },
  { title: 'Team', key: 'teamName' },
  { title: 'Active', key: 'active' },
  { title: '', key: 'actions', sortable: false }
]

async function load() {
  const params = roleFilter.value ? { role: roleFilter.value } : {}
  const { data } = await api.get('/users', { params })
  users.value = data.data
}
onMounted(load)

async function toggleActive(item) {
  await api.patch(`/users/${item.id}/active`, null, { params: { value: !item.active } })
  await load()
}

async function del(item) {
  if (!confirm(`Delete ${item.email}?`)) return
  await api.delete(`/users/${item.id}`)
  await load()
}
</script>
