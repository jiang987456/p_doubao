<template>
	<div>
		<el-dialog
			:title="title"
			:close-on-click-modal="false"
			:close-on-press-escape="false"
			v-model="dialogVisible"
			width="600px"
			append-to-body
			@close="dialogClose"
			destroy-on-close>
			<el-form ref="dataFormRef" :model="dataForm" :rules="dataRule" label-width="120px" v-loading="formLoading">
				<el-row :gutter="20">
					<el-col :span="12">
						<el-form-item label="通知编号" prop="tongzhibianhao">
							<el-input placeholder="请输入" v-model="dataForm.tongzhibianhao" :disabled="optType=='info'"></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="账号" prop="zhanghao">
							<el-input placeholder="请输入" v-model="dataForm.zhanghao" :disabled="optType=='info'"></el-input>
						</el-form-item>
					</el-col>
				</el-row>
				<el-row :gutter="20">
					<el-col :span="12">
						<el-form-item label="手机" prop="shouji">
							<el-input placeholder="请输入" v-model="dataForm.shouji" :disabled="optType=='info'"></el-input>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="发送状态" prop="status">
							<el-select v-model="dataForm.status" placeholder="请选择" style="width:100%;" :disabled="optType=='info'">
								<el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
							</el-select>
						</el-form-item>
					</el-col>
				</el-row>
				<el-row :gutter="20">
					<el-col :span="12">
						<el-form-item label="重试次数" prop="retryCount">
							<el-input-number v-model="dataForm.retryCount" :min="0" style="width: 100%;" :disabled="optType=='info'"></el-input-number>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="最后重试时间" prop="lastRetryTime">
							<el-date-picker v-model="dataForm.lastRetryTime" type="datetime" placeholder="选择日期" style="width: 100%;" :disabled="optType=='info'"></el-date-picker>
						</el-form-item>
					</el-col>
				</el-row>
				<el-row :gutter="20">
					<el-col :span="24">
						<el-form-item label="错误信息" prop="errorMessage">
							<el-input type="textarea" placeholder="请输入" v-model="dataForm.errorMessage" :disabled="optType=='info'"></el-input>
						</el-form-item>
					</el-col>
				</el-row>
			</el-form>
			<template #footer>
				<el-button @click="dialogVisible = false" v-if="optType!='info'">取 消</el-button>
				<el-button type="primary" @click="dataFormSubmitHandle()" v-if="optType!='info'">确 定</el-button>
			</template>
		</el-dialog>
	</div>
</template>

<script setup>
import { reactive, ref, getCurrentInstance, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
const context = getCurrentInstance()?.appContext.config.globalProperties;
const tableName = 'tongzhijilu'

//弹窗数据
const dialogVisible = ref(false)
const formLoading = ref(false)
const dataFormRef = ref(null)
const title = ref('')
const optType = ref('')
const crossTable = ref('')
const statusColumnName = ref('')
const tips = ref('')
const statusColumnValue = ref('')
const crossRow = ref(null)
const emit = defineEmits(['formModelChange'])
//状态选项
const statusOptions = ref([
	{ label: '待发送', value: 0 },
	{ label: '已发送', value: 1 },
	{ label: '发送失败', value: 2 },
	{ label: '重试失败', value: 3 }
])

//弹窗内容
const dataForm = reactive({
	id: null
})
//校验
const dataRule = reactive({
	tongzhibianhao: [{ required: true, message: '请输入', trigger: 'blur' }],
	zhanghao: [{ required: true, message: '请输入', trigger: 'blur' }],
	shouji: [{ required: true, message: '请输入', trigger: 'blur' }],
	status: [{ required: true, message: '请选择', trigger: 'change' }]
})
//方法
const init = (id, type) => {
	//重置表单
	dataFormRef.value?.resetFields()
	//清除校验
	nextTick(() => {
		dataFormRef.value?.clearValidate()
	})
	dialogVisible.value = true
	optType.value = type || 'add'
	switch (optType.value) {
		case 'add':
			title.value = '新增'
			break
		case 'edit':
			title.value = '修改'
			detail(id)
			break
		case 'info':
			title.value = '查看'
			detail(id)
			break
	}
}
const detail = (id) => {
	formLoading.value = true
	context.$http({
		url: `${tableName}/info/` + id,
		method: 'get'
	}).then(res => {
		formLoading.value = false
		Object.assign(dataForm, res.data.data)
	})
}
const dialogClose = () => {
	dataForm.id = null
	Object.keys(dataForm).forEach(key => {
		dataForm[key] = null
	})
}
const dataFormSubmitHandle = () => {
	dataFormRef.value.validate((valid) => {
		if (valid) {
			formLoading.value = true
			let url = optType.value === 'add' ? `${tableName}/save` : `${tableName}/update`
			let params = JSON.parse(JSON.stringify(dataForm))
			context.$http({
				url: url,
				method: 'post',
				data: params
			}).then(res => {
				formLoading.value = false
				if (res.data && res.data.code === 0) {
					context?.$toolUtil.message('操作成功', 'success', () => {
						dialogVisible.value = false
						emit('formModelChange')
					})
				} else {
					context?.$toolUtil.message(res.data.msg, 'error')
				}
			})
		}
	})
}
defineExpose({ init })
</script>
