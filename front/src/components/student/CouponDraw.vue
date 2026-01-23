<template>
    <div class="coupon-draw">
      <h3>🎁 每日抽奖</h3>
  
      <!-- 显示抽奖结果 -->
      <p v-if="prize" class="prize">恭喜你获得：{{ prize }}</p>
  
      <!-- 提示今日已抽奖 -->
      <p v-if="hasDrawn && !isFirstDraw" class="no-more">⏰ 今日次数已用完，明天再来哦～</p>
  
      <!-- 抽奖按钮 -->
      <button @click="drawCoupon" :class="{ 'drawn-button': hasDrawn }">
        {{ hasDrawn ? '已抽奖' : '点击抽奖' }}
      </button>
    </div>
  </template>
  
  <script setup>
  import { ref } from 'vue'
  
  const prize = ref(null)
  const hasDrawn = ref(false)
  const isFirstDraw = ref(true)
  
  const drawCoupon = () => {
    if (hasDrawn.value) return
  
    // 模拟抽奖逻辑
    const prizes = ['5元优惠券', '10元优惠券', '20元优惠券']
    const result = prizes[Math.floor(Math.random() * prizes.length)]
  
    prize.value = result
    hasDrawn.value = true
    isFirstDraw.value = false
  }
  </script>
  
  <style scoped>
  .coupon-draw {
    margin: 20px;
    text-align: center;
  }
  
  .prize {
    color: green;
    font-weight: bold;
  }
  
  .no-more {
    color: #888;
    font-style: italic;
    margin-top: 10px;
  }
  
  button {
    background-color: red;
    color: white;
    border: none;
    padding: 10px 20px;
    font-size: 16px;
    border-radius: 5px;
    cursor: pointer;
    transition: all 0.3s ease;
  }
  
  /* 灰红色样式 */
  button.drawn-button {
    background-color: #cc6666; /* 灰红色 */
    color: #eee;
    cursor: default;
  }
  </style>