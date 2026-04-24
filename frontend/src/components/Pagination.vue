<template>
  <div class="pagination">
    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[10, 20, 50, 100]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'

interface Props {
  total: number
  page?: number
  limit?: number
}

const props = withDefaults(defineProps<Props>(), {
  page: 1,
  limit: 10
})

const emit = defineEmits<{
  'update:page': [page: number]
  'update:limit': [limit: number]
  change: [page: number, limit: number]
}>()

const currentPage = ref(props.page)
const pageSize = ref(props.limit)

watch(() => props.page, (val) => {
  currentPage.value = val
})

watch(() => props.limit, (val) => {
  pageSize.value = val
})

function handleSizeChange(val: number) {
  emit('update:limit', val)
  emit('change', currentPage.value, val)
}

function handleCurrentChange(val: number) {
  emit('update:page', val)
  emit('change', val, pageSize.value)
}
</script>

<style lang="scss" scoped>
.pagination {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}
</style>
