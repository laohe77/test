<template>
  <div class="page">
    <el-card shadow="never">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          clearable
          placeholder="搜索姓名、公司、电话、邮箱"
          style="max-width: 320px"
          @clear="search"
          @keyup.enter="search"
        />
        <el-button type="primary" @click="search">搜索</el-button>
        <el-button type="primary" plain @click="goNew">新建客户</el-button>
      </div>

      <el-table v-loading="loading" :data="items" stripe style="width: 100%; margin-top: 16px">
        <el-table-column prop="id" label="ID" width="72" />
        <el-table-column prop="name" label="姓名" min-width="100" />
        <el-table-column prop="company" label="公司" min-width="120" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="160" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" type="success" v-if="row.status === 'ACTIVE'">{{ row.status }}</el-tag>
            <el-tag size="small" v-else>{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="goEdit(row.id)">编辑</el-button>
            <el-button type="danger" link @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @current-change="load"
          @size-change="load"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteCustomer, fetchCustomers, type Customer } from '@/api/customers'

const router = useRouter()

const loading = ref(false)
const items = ref<Customer[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const keyword = ref('')

async function load() {
  loading.value = true
  try {
    const data = await fetchCustomers(page.value, size.value, keyword.value || undefined)
    items.value = data.items
    total.value = data.total
  } catch {
    ElMessage.error('加载客户列表失败')
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  return load()
}

function goNew() {
  router.push({ name: 'customer-new' })
}

function goEdit(id?: number) {
  if (id == null) return
  router.push({ name: 'customer-edit', params: { id: String(id) } })
}

async function onDelete(row: Customer) {
  if (row.id == null) return
  try {
    await ElMessageBox.confirm(`确定删除客户「${row.name}」吗？`, '确认', { type: 'warning' })
    await deleteCustomer(row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    if (e === 'cancel') return
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  load()
})
</script>

<style scoped>
.page {
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
}

.toolbar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
