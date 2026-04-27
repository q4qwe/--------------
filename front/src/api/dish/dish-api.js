import axios from 'axios'

const service = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export const dishApi = {
  getDishList: (params) => service({
    url: '/product/merchant/' + (params.merchantId || 1),
    method: 'GET',
    params: {
      pageNum: params.page || 1,
      pageSize: params.pageSize || 10
    }
  }),
  getDishById: (id) => service({
    url: `/product/${id}`,
    method: 'GET'
  }),
  addDish: (dish) => service({
    url: '/product',
    method: 'POST',
    data: dish
  }),
  updateDish: (dish) => service({
    url: '/product',
    method: 'PUT',
    data: dish
  }),
  updateDishStatus: (id, status) => service({
    url: `/product/status/${id}`,
    method: 'PUT',
    params: { status }
  })
}
