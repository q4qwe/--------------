<template>
  <div class="merchant-dish-container">
    <h2 class="page-title">商品管理</h2>
    
    <!-- 操作栏 -->
    <div class="action-bar">
      <el-button type="primary" @click="showAddForm">
        <el-icon><Plus /></el-icon> 添加商品
      </el-button>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索商品名称"
        prefix-icon="el-icon-search"
        style="width: 300px; margin-left: 20px;"
        @keyup.enter="handleSearch"
      />
      <el-select
        v-model="categoryId"
        placeholder="选择分类"
        style="width: 150px; margin-left: 20px;"
        @change="handleSearch"
      >
        <el-option label="全部分类" value="" />
        <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
      </el-select>
      <el-select
        v-model="statusFilter"
        placeholder="选择状态"
        style="width: 120px; margin-left: 20px;"
        @change="handleSearch"
      >
        <el-option label="全部状态" value="" />
        <el-option label="上架" value="1" />
        <el-option label="下架" value="0" />
      </el-select>
    </div>
    
    <!-- 商品列表 -->
    <div class="dish-list">
      <div v-if="loading" class="loading">
        <el-skeleton :rows="5" animated />
      </div>
      <div v-else-if="dishes.length === 0" class="empty">
        <el-empty description="暂无商品" />
      </div>
      <el-table v-else :data="dishes" style="width: 100%">
        <el-table-column prop="id" label="商品ID" width="80" />
        <el-table-column label="商品图片" width="100">
          <template #default="scope">
            <el-image
              :src="scope.row.imageUrl"
              fit="cover"
              style="width: 80px; height: 80px;"
              :preview-src-list="[scope.row.imageUrl]"
            />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="150" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.price.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100" />
        <el-table-column prop="salesCount" label="销量" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="showEditForm(scope.row)">
              编辑
            </el-button>
            <el-button
              size="small"
              :type="scope.row.status === 1 ? 'warning' : 'success'"
              @click="toggleStatus(scope.row.id, scope.row.status === 1 ? 0 : 1)"
            >
              {{ scope.row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button size="small" type="danger" @click="deleteDish(scope.row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 添加商品弹窗 -->
    <el-dialog
      v-model="addDialogVisible"
      title="添加商品"
      width="600px"
    >
      <el-form :model="addForm" :rules="addRules" ref="addFormRef">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="addForm.categoryId" placeholder="请选择分类">
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品价格" prop="price">
          <el-input-number v-model="addForm.price" :min="0.01" :step="0.01" :precision="2" placeholder="请输入价格" />
        </el-form-item>
        <el-form-item label="商品库存" prop="stock">
          <el-input-number v-model="addForm.stock" :min="0" :step="1" placeholder="请输入库存" />
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input v-model="addForm.description" type="textarea" :rows="3" placeholder="请输入商品描述" />
        </el-form-item>
        <el-form-item label="商品图片" prop="imageUrl">
          <el-upload
            class="avatar-uploader"
            action="#"
            :show-file-list="false"
            :on-change="handleImageUpload"
            accept="image/*"
          >
            <img v-if="addForm.imageUrl" :src="addForm.imageUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">点击上传商品图片</div>
        </el-form-item>
        <el-form-item label="商品状态" prop="status">
          <el-switch v-model="addForm.status" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddForm">确认添加</el-button>
      </template>
    </el-dialog>
    
    <!-- 编辑商品弹窗 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑商品"
      width="600px"
    >
      <el-form :model="editForm" :rules="editRules" ref="editFormRef">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="editForm.categoryId" placeholder="请选择分类">
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品价格" prop="price">
          <el-input-number v-model="editForm.price" :min="0.01" :step="0.01" :precision="2" placeholder="请输入价格" />
        </el-form-item>
        <el-form-item label="商品库存" prop="stock">
          <el-input-number v-model="editForm.stock" :min="0" :step="1" placeholder="请输入库存" />
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input v-model="editForm.description" type="textarea" :rows="3" placeholder="请输入商品描述" />
        </el-form-item>
        <el-form-item label="商品图片" prop="imageUrl">
          <el-upload
            class="avatar-uploader"
            action="#"
            :show-file-list="false"
            :on-change="handleImageUpload.bind(this, 'edit')"
            accept="image/*"
          >
            <img v-if="editForm.imageUrl" :src="editForm.imageUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">点击上传商品图片</div>
        </el-form-item>
        <el-form-item label="商品状态" prop="status">
          <el-switch v-model="editForm.status" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEditForm">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, computed } from 'vue';
import { Plus } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import { useMerchantStore } from '../../stores/user/merchant-store';

const merchantStore = useMerchantStore();

// 状态变量
const loading = ref(false);
const dishes = ref([]);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(10);
const searchKeyword = ref('');
const categoryId = ref('');
const statusFilter = ref('');

// 分类列表
const categories = ref([
  { id: 1, name: '主食' },
  { id: 2, name: '菜品' },
  { id: 3, name: '汤品' },
  { id: 4, name: '饮品' },
  { id: 5, name: '小吃' }
]);

// 添加商品
const addDialogVisible = ref(false);
const addFormRef = ref(null);
const addForm = reactive({
  name: '',
  categoryId: '',
  price: 0,
  stock: 0,
  description: '',
  imageUrl: '',
  status: 1
});
const addRules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'blur' }],
  price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入商品库存', trigger: 'blur' }]
};

// 编辑商品
const editDialogVisible = ref(false);
const editFormRef = ref(null);
const editForm = reactive({
  id: '',
  name: '',
  categoryId: '',
  price: 0,
  stock: 0,
  description: '',
  imageUrl: '',
  status: 1
});
const editRules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'blur' }],
  price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入商品库存', trigger: 'blur' }]
};

// 获取商品列表
const getDishList = async () => {
  loading.value = true;
  try {
    // 这里需要调用实际的商品列表接口，暂时模拟
    // const response = await merchantStore.getProductsByMerchantId(merchantId, searchKeyword.value, categoryId.value, statusFilter.value, pageNum.value, pageSize.value);
    // if (response.success) {
    //   dishes.value = response.data.records;
    //   total.value = response.data.total;
    // }
    
    // 模拟数据
    const mockDishes = [
      {
        id: 1,
        name: '红烧肉',
        categoryId: 2,
        categoryName: '菜品',
        price: 20.00,
        stock: 100,
        salesCount: 128,
        status: 1,
        imageUrl: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      },
      {
        id: 2,
        name: '宫保鸡丁',
        categoryId: 2,
        categoryName: '菜品',
        price: 16.00,
        stock: 80,
        salesCount: 105,
        status: 1,
        imageUrl: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      },
      {
        id: 3,
        name: '米饭',
        categoryId: 1,
        categoryName: '主食',
        price: 3.00,
        stock: 200,
        salesCount: 256,
        status: 1,
        imageUrl: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      },
      {
        id: 4,
        name: '可乐',
        categoryId: 4,
        categoryName: '饮品',
        price: 5.00,
        stock: 150,
        salesCount: 89,
        status: 0,
        imageUrl: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      }
    ];
    
    // 过滤数据
    let filteredDishes = mockDishes;
    if (searchKeyword.value) {
      filteredDishes = filteredDishes.filter(dish => dish.name.includes(searchKeyword.value));
    }
    if (categoryId.value) {
      filteredDishes = filteredDishes.filter(dish => dish.categoryId === parseInt(categoryId.value));
    }
    if (statusFilter.value) {
      filteredDishes = filteredDishes.filter(dish => dish.status === parseInt(statusFilter.value));
    }
    
    dishes.value = filteredDishes;
    total.value = filteredDishes.length;
  } catch (error) {
    ElMessage.error('获取商品列表失败');
  } finally {
    loading.value = false;
  }
};

// 处理搜索
const handleSearch = () => {
  pageNum.value = 1;
  getDishList();
};

// 处理分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size;
  getDishList();
};

// 处理分页当前页变化
const handleCurrentChange = (current) => {
  pageNum.value = current;
  getDishList();
};

// 显示添加商品表单
const showAddForm = () => {
  // 重置表单
  Object.assign(addForm, {
    name: '',
    categoryId: '',
    price: 0,
    stock: 0,
    description: '',
    imageUrl: '',
    status: 1
  });
  addDialogVisible.value = true;
};

// 显示编辑商品表单
const showEditForm = (row) => {
  // 填充表单数据
  Object.assign(editForm, {
    id: row.id,
    name: row.name,
    categoryId: row.categoryId,
    price: row.price,
    stock: row.stock,
    description: row.description || '',
    imageUrl: row.imageUrl,
    status: row.status
  });
  editDialogVisible.value = true;
};

// 处理图片上传
const handleImageUpload = (formType, file) => {
  // 这里需要调用实际的图片上传接口，暂时模拟
  const reader = new FileReader();
  reader.onload = (e) => {
    if (formType === 'edit') {
      editForm.imageUrl = e.target.result;
    } else {
      addForm.imageUrl = e.target.result;
    }
  };
  reader.readAsDataURL(file.raw);
};

// 提交添加表单
const submitAddForm = async () => {
  if (!addFormRef.value) return;
  
  addFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 这里需要调用实际的添加商品接口
        ElMessage.success('商品添加成功');
        addDialogVisible.value = false;
        getDishList();
      } catch (error) {
        ElMessage.error('商品添加失败');
      }
    }
  });
};

// 提交编辑表单
const submitEditForm = async () => {
  if (!editFormRef.value) return;
  
  editFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 这里需要调用实际的编辑商品接口
        ElMessage.success('商品修改成功');
        editDialogVisible.value = false;
        getDishList();
      } catch (error) {
        ElMessage.error('商品修改失败');
      }
    }
  });
};

// 切换商品状态
const toggleStatus = async (id, status) => {
  try {
    // 这里需要调用实际的更新商品状态接口
    ElMessage.success(status === 1 ? '商品上架成功' : '商品下架成功');
    getDishList();
  } catch (error) {
    ElMessage.error('操作失败');
  }
};

// 删除商品
const deleteDish = async (id) => {
  try {
    // 这里需要调用实际的删除商品接口
    ElMessage.success('商品删除成功');
    getDishList();
  } catch (error) {
    ElMessage.error('商品删除失败');
  }
};

// 初始化
onMounted(() => {
  getDishList();
});
</script>

<style scoped>
.merchant-dish-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  font-size: 24px;
  margin-bottom: 30px;
  color: #333;
}

.action-bar {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.dish-list {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 20px;
  margin-bottom: 30px;
}

.loading {
  padding: 20px 0;
}

.empty {
  padding: 40px 0;
}

.pagination {
  text-align: center;
  margin-top: 30px;
}

.avatar-uploader {
  display: flex;
  justify-content: center;
  margin-bottom: 10px;
}

.avatar {
  width: 120px;
  height: 120px;
  border-radius: 8px;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #999;
  width: 120px;
  height: 120px;
  line-height: 120px;
  text-align: center;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  transition: border-color 0.3s;
}

.avatar-uploader-icon:hover {
  border-color: #1890ff;
}

.upload-tip {
  text-align: center;
  font-size: 12px;
  color: #999;
}

@media (max-width: 768px) {
  .action-bar {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  
  .action-bar .el-input {
    width: 100% !important;
    margin-left: 0 !important;
  }
  
  .action-bar .el-select {
    width: 100% !important;
    margin-left: 0 !important;
  }
}
</style>