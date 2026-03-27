<template>
  <div class="page">
    <el-card v-loading="loading" shadow="never">
      <template #header>
        <span class="card-title">{{ isEdit ? '编辑客户' : '新建客户' }}</span>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px" style="max-width: 560px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" maxlength="128" show-word-limit />
        </el-form-item>
        <el-form-item label="公司" prop="company">
          <el-input v-model="form.company" maxlength="128" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" maxlength="32" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" maxlength="128" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="选择状态" style="width: 100%">
            <el-option label="ACTIVE" value="ACTIVE" />
            <el-option label="INACTIVE" value="INACTIVE" />
            <el-option label="LEAD" value="LEAD" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" rows="4" maxlength="512" show-word-limit />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="onSubmit">保存</el-button>
          <el-button @click="back">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { createCustomer, getCustomer, updateCustomer, type Customer } from '@/api/customers'

const router = useRouter()

const props = defineProps<{ id?: string }>()

const isEdit = computed(() => !!props.id)

const formRef = ref<FormInstance>()
const loading = ref(false)
const saving = ref(false)

const form = reactive<Customer>({
  name: '',
  phone: '',
  email: '',
  company: '',
  status: 'ACTIVE',
  remark: '',
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
}

async function loadOne() {
  if (!props.id) return
  loading.value = true
  try {
    const id = Number(props.id)
    const c = await getCustomer(id)
    form.name = c.name
    form.phone = c.phone ?? ''
    form.email = c.email ?? ''
    form.company = c.company ?? ''
    form.status = c.status ?? 'ACTIVE'
    form.remark = c.remark ?? ''
  } catch {
    ElMessage.error('加载客户失败')
    back()
  } finally {
    loading.value = false
  }
}

function back() {
  router.push({ name: 'customers' })
}

async function onSubmit() {
  const f = formRef.value
  if (!f) return
  await f.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      if (isEdit.value && props.id) {
        await updateCustomer(Number(props.id), { ...form })
        ElMessage.success('已保存')
      } else {
        await createCustomer({ ...form })
        ElMessage.success('已创建')
      }
      await router.push({ name: 'customers' })
    } catch (e: unknown) {
      const msg =
        (e as { response?: { data?: { message?: string } } })?.response?.data?.message || '保存失败'
      ElMessage.error(msg)
    } finally {
      saving.value = false
    }
  })
}

onMounted(() => {
  if (isEdit.value) {
    loadOne()
  }
})
</script>

<style scoped>
.page {
  max-width: 720px;
  width: 100%;
  margin: 0 auto;
}

.card-title {
  font-weight: 600;
}
</style>
