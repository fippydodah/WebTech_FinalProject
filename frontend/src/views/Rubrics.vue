<template>
  <v-row>
    <v-col cols="12" md="4">
      <v-card>
        <v-card-title>Rubrics</v-card-title>
        <v-list>
          <v-list-item v-for="r in rubrics" :key="r.id" @click="select(r)" :active="selected?.id === r.id">
            <v-list-item-title>{{ r.name }}</v-list-item-title>
            <v-list-item-subtitle>{{ r.criteria?.length ?? 0 }} criteria</v-list-item-subtitle>
          </v-list-item>
        </v-list>
      </v-card>
    </v-col>

    <v-col cols="12" md="8">
      <!-- Detail panel -->
      <v-card v-if="selected" class="mb-4">
        <v-card-title>{{ selected.name }}</v-card-title>
        <v-card-text>
          <v-table density="compact">
            <thead>
              <tr>
                <th>Criterion</th>
                <th>Description</th>
                <th>Max Score</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="c in selected.criteria" :key="c.id">
                <td>{{ c.name }}</td>
                <td>{{ c.description }}</td>
                <td>{{ c.maxScore }}</td>
              </tr>
            </tbody>
          </v-table>
        </v-card-text>
      </v-card>

      <!-- Confirmation dialog -->
      <v-dialog v-model="confirmDialog" max-width="360">
        <v-card>
          <v-card-title>Confirm</v-card-title>
          <v-card-text>Are you sure you want to create this rubric?</v-card-text>
          <v-card-actions>
            <v-spacer />
            <v-btn @click="confirmDialog = false">Cancel</v-btn>
            <v-btn color="primary" @click="confirmedSave">Confirm</v-btn>
          </v-card-actions>
        </v-card>
      </v-dialog>

      <!-- Create form (admin only) -->
      <v-card v-if="auth.isAdmin">
        <v-card-title>Create New Rubric</v-card-title>
        <v-card-text>
          <v-text-field v-model="name" label="Rubric name" />
          <div v-for="(c, i) in criteria" :key="i" class="mb-3 pa-3 bg-grey-lighten-5 rounded">
            <v-row dense>
              <v-col cols="12" sm="4">
                <v-text-field v-model="c.name" label="Criterion name" density="compact" />
              </v-col>
              <v-col cols="12" sm="6">
                <v-text-field v-model="c.description" label="Description" density="compact" />
              </v-col>
              <v-col cols="12" sm="2">
                <v-text-field v-model.number="c.maxScore" label="Max" type="number" density="compact" />
              </v-col>
            </v-row>
            <v-btn size="small" color="error" variant="text" @click="criteria.splice(i, 1)">Remove</v-btn>
          </div>
          <v-btn variant="outlined" class="mr-2" @click="criteria.push({ name: '', description: '', maxScore: 10 })">
            Add Criterion
          </v-btn>
          <v-btn color="primary" class="mr-2" @click="confirmDialog = true" :loading="saving">Save Rubric</v-btn>
          <v-btn variant="text" @click="cancel">Cancel</v-btn>
          <v-alert v-if="error" type="error" class="mt-3">{{ error }}</v-alert>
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
const rubrics = ref([])
const selected = ref(null)
const name = ref('')
const criteria = ref([{ name: '', description: '', maxScore: 10 }])
const saving = ref(false)
const error = ref('')
const confirmDialog = ref(false)

async function load() {
  const { data } = await api.get('/rubrics')
  rubrics.value = data.data
  // Fetch full criteria for each rubric
  await Promise.all(rubrics.value.map(async r => {
    if (!r.criteria) {
      const { data: d } = await api.get(`/rubrics/${r.id}`)
      Object.assign(r, d.data)
    }
  }))
}
onMounted(load)

async function select(r) {
  const { data } = await api.get(`/rubrics/${r.id}`)
  selected.value = data.data
}

function cancel() {
  name.value = ''
  criteria.value = [{ name: '', description: '', maxScore: 10 }]
  error.value = ''
}

function confirmedSave() {
  confirmDialog.value = false
  save()
}

async function save() {
  saving.value = true
  error.value = ''
  try {
    await api.post('/rubrics', { name: name.value, criteria: criteria.value })
    cancel()
    await load()
  } catch (e) {
    error.value = e.response?.data?.message || 'Failed'
  } finally {
    saving.value = false
  }
}
</script>
