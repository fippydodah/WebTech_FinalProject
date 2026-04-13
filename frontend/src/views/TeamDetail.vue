<template>
  <div v-if="team">
    <v-card class="mb-4">
      <v-card-title>{{ team.name }}</v-card-title>
      <v-card-subtitle>{{ team.sectionName }}</v-card-subtitle>
      <v-card-text>{{ team.description }}</v-card-text>
    </v-card>

    <v-row>
      <v-col cols="12" md="6">
        <v-card>
          <v-card-title>Members</v-card-title>
          <v-list>
            <v-list-item v-for="m in team.members" :key="m.id">
              <v-list-item-title>{{ m.firstName }} {{ m.lastName }}</v-list-item-title>
              <v-list-item-subtitle>{{ m.email }}</v-list-item-subtitle>
              <template #append v-if="canEdit">
                <v-btn size="small" color="error" @click="removeMember(m.id)">Remove</v-btn>
              </template>
            </v-list-item>
          </v-list>
          <v-card-text v-if="canEdit">
            <v-select v-model="addUserId" :items="freeStudents" item-title="email" item-value="id" label="Add student" />
            <v-btn @click="addMember" color="primary">Add</v-btn>
          </v-card-text>
        </v-card>
      </v-col>

      <v-col cols="12" md="6">
        <v-card>
          <v-card-title>Instructors</v-card-title>
          <v-list>
            <v-list-item v-for="i in team.instructors" :key="i.id">
              <v-list-item-title>{{ i.firstName }} {{ i.lastName }}</v-list-item-title>
              <template #append v-if="auth.isAdmin">
                <v-btn size="small" color="error" @click="removeInstructor(i.id)">Remove</v-btn>
              </template>
            </v-list-item>
          </v-list>
          <v-card-text v-if="auth.isAdmin">
            <v-select v-model="addInstId" :items="instructors" item-title="email" item-value="id" label="Add instructor" />
            <v-btn @click="addInstructor" color="primary">Add</v-btn>
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import api from '../api'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const auth = useAuthStore()
const team = ref(null)
const allUsers = ref([])
const addUserId = ref(null)
const addInstId = ref(null)

const canEdit = computed(() => auth.isAdmin || auth.isInstructor)
const freeStudents = computed(() => allUsers.value.filter(u => u.role === 'STUDENT' && !u.teamId && u.sectionId === team.value?.sectionId))
const instructors = computed(() => allUsers.value.filter(u => u.role === 'INSTRUCTOR'))

async function load() {
  const { data } = await api.get(`/teams/${route.params.id}`)
  team.value = data.data
  if (canEdit.value) {
    const u = await api.get('/users')
    allUsers.value = u.data.data
  }
}
onMounted(load)

async function addMember() {
  if (!addUserId.value) return
  await api.post(`/teams/${team.value.id}/members/${addUserId.value}`)
  addUserId.value = null
  await load()
}
async function removeMember(uid) {
  await api.delete(`/teams/${team.value.id}/members/${uid}`)
  await load()
}
async function addInstructor() {
  if (!addInstId.value) return
  await api.post(`/teams/${team.value.id}/instructors/${addInstId.value}`)
  addInstId.value = null
  await load()
}
async function removeInstructor(uid) {
  await api.delete(`/teams/${team.value.id}/instructors/${uid}`)
  await load()
}
</script>
