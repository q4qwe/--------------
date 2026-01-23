import { defineStore } from 'pinia'
import { ElMessage } from 'element-plus'

export const useCartStore = defineStore('cart', {
    state: () => ({
        items: [],
        totalQuantity: 0,
        totalPrice: 0,
        cartId: 1
    }),
    getters: {
        // 计算购物车中商品的总价格
        getTotalPrice: (state) => {
            return state.items.reduce((total, item) => {
                return total + item.dish.price * item.quantity;
            }, 0);
        },
        // 计算购物车中商品的总数量
        getTotalQuantity: (state) => {
            return state.items.reduce((sum, item) => sum + item.quantity, 0);
        }
    },
    actions: {
        /**
         * 添加菜品到购物车
         * @param {Object} dish - 菜品对象
         */
        addToCart(dish) {
            const existingItem = this.items.find(item => item.dish.id === dish.id);
            if (existingItem) {
                existingItem.quantity++;
            } else {
                this.items.push({ dish, quantity: 1 });
            }
            this.totalQuantity++;
            this.totalPrice += dish.price;
            ElMessage.success(`已添加 ${dish.name} 到购物车`);
        },
        /**
         * 清空购物车
         */
        clearCart() {
            this.items = [];
            this.totalQuantity = 0;
            this.totalPrice = 0;
            ElMessage.success('购物车已清空');
        },
        /**
         * 从购物车移除菜品
         * @param {number} index - 购物车项的索引
         */
        removeFromCart(index) {
            const item = this.items[index];
            this.totalQuantity -= item.quantity;
            this.totalPrice -= item.dish.price * item.quantity;
            this.items.splice(index, 1);
            ElMessage.success('菜品已从购物车移除');
        },
        /**
         * 更新购物车菜品数量
         * @param {number} index - 购物车项的索引
         * @param {number} newQuantity - 新的菜品数量
         */
        updateQuantity(index, newQuantity) {
            const item = this.items[index];
            const diff = newQuantity - item.quantity;
            this.totalQuantity += diff;
            this.totalPrice += item.dish.price * diff;
            item.quantity = newQuantity;
            ElMessage.success('购物车菜品数量已更新');
        },
        /**
         * 获取购物车信息
         */
        fetchCart() {
            // 本地操作，无需获取
        }
    }
});

// 封装一个外部的添加到购物车函数
export const externalAddToCart = (dish) => {
    const cartStore = useCartStore();
    cartStore.addToCart(dish);
};