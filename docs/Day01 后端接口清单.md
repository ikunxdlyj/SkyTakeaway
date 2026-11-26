# Day01 后端接口清单

以 Day01 后端初始工程的 `day01` 分支（`9f7c089`）和配套接口 JSON 为准。课程共定义 **72 个接口**，初始工程已有 **2 个**，还需编写 **70 个**。

| 客户端 | 课程接口 | 已有 | 待编写 |
| --- | ---: | ---: | ---: |
| 管理端 | 47 | 2 | 45 |
| 用户端 | 25 | 0 | 25 |
| 合计 | 72 | 2 | 70 |

## 已有接口（2 个）

| 方法 | 后端路径 | 功能和当前行为 |
| --- | --- | --- |
| `POST` | `/admin/employee/login` | 员工用用户名和密码登录。服务端检查账号状态，成功后返回员工信息和 JWT。 |
| `POST` | `/admin/employee/logout` | 已登录员工退出。请求携带 `token`，当前服务端返回成功，客户端清除本地登录状态。 |

这两个接口均在初始工程的 [EmployeeController](../资料/day01/后端初始工程/sky-take-out/sky-server/src/main/java/com/sky/controller/admin/EmployeeController.java) 中。

## 待编写的管理端接口（45 个）

### 员工管理（6 个）

| 方法 | 后端路径 | 功能 |
| --- | --- | --- |
| `POST` | `/admin/employee` | 新增员工账号和基本资料。 |
| `GET` | `/admin/employee/page` | 分页查询员工，支持按姓名筛选。 |
| `GET` | `/admin/employee/{id}` | 按员工 ID 查询详情，用于编辑回显。 |
| `PUT` | `/admin/employee` | 修改指定员工的基本资料。 |
| `POST` | `/admin/employee/status/{status}` | 启用或禁用指定员工账号。 |
| `PUT` | `/admin/employee/editPassword` | 校验旧密码并设置新密码。 |

### 分类管理（6 个）

| 方法 | 后端路径 | 功能 |
| --- | --- | --- |
| `POST` | `/admin/category` | 新增菜品或套餐分类，设置名称和排序。 |
| `GET` | `/admin/category/page` | 按名称和类型筛选，分页查询分类。 |
| `GET` | `/admin/category/list` | 按类型查询分类列表，供管理端选择分类。 |
| `PUT` | `/admin/category` | 修改指定分类的名称、类型或排序。 |
| `DELETE` | `/admin/category` | 按 ID 删除分类。 |
| `POST` | `/admin/category/status/{status}` | 启用或禁用指定分类。 |

### 菜品管理（7 个）

| 方法 | 后端路径 | 功能 |
| --- | --- | --- |
| `POST` | `/admin/dish` | 新增菜品及口味选项。 |
| `GET` | `/admin/dish/page` | 按菜品名称、分类和销售状态筛选，分页查询菜品。 |
| `GET` | `/admin/dish/list` | 按分类查询菜品列表，供配置套餐等功能使用。 |
| `GET` | `/admin/dish/{id}` | 查询菜品和口味详情。 |
| `PUT` | `/admin/dish` | 修改菜品资料及口味。 |
| `DELETE` | `/admin/dish` | 按 ID 列表批量删除菜品。 |
| `POST` | `/admin/dish/status/{status}` | 将指定菜品起售或停售。 |

### 套餐管理（6 个）

| 方法 | 后端路径 | 功能 |
| --- | --- | --- |
| `POST` | `/admin/setmeal` | 新增套餐并配置包含的菜品和份数。 |
| `GET` | `/admin/setmeal/page` | 按套餐名称、分类和销售状态筛选，分页查询套餐。 |
| `GET` | `/admin/setmeal/{id}` | 查询套餐资料及包含的菜品。 |
| `PUT` | `/admin/setmeal` | 修改套餐资料及菜品组合。 |
| `DELETE` | `/admin/setmeal` | 按 ID 列表批量删除套餐。 |
| `POST` | `/admin/setmeal/status/{status}` | 将指定套餐起售或停售。 |

### 店铺和文件（3 个）

| 方法 | 后端路径 | 功能 |
| --- | --- | --- |
| `GET` | `/admin/shop/status` | 查询店铺当前处于营业还是打烊状态。 |
| `PUT` | `/admin/shop/{status}` | 设置店铺营业或打烊。 |
| `POST` | `/admin/common/upload` | 上传菜品或套餐图片等文件，返回可访问的文件地址。 |

### 订单管理（8 个）

| 方法 | 后端路径 | 功能 |
| --- | --- | --- |
| `GET` | `/admin/order/conditionSearch` | 按订单号、手机号、状态或时间范围搜索订单。 |
| `GET` | `/admin/order/statistics` | 统计待接单、已接单和派送中的订单数量。 |
| `GET` | `/admin/order/details/{id}` | 查询订单资料和商品明细。 |
| `PUT` | `/admin/order/confirm` | 接受用户订单，更新为已接单。 |
| `PUT` | `/admin/order/rejection` | 拒绝订单并记录拒单原因。 |
| `PUT` | `/admin/order/cancel` | 取消订单并记录取消原因。 |
| `PUT` | `/admin/order/delivery/{id}` | 将订单更新为派送中。 |
| `PUT` | `/admin/order/complete/{id}` | 将配送完毕的订单标记为已完成。 |

### 工作台（4 个）

| 方法 | 后端路径 | 功能 |
| --- | --- | --- |
| `GET` | `/admin/workspace/businessData` | 查询今日营业额、有效订单数、完成率、客单价和新增用户数。 |
| `GET` | `/admin/workspace/overviewOrders` | 查询工作台的订单状态总览。 |
| `GET` | `/admin/workspace/overviewDishes` | 查询起售和停售菜品的数量。 |
| `GET` | `/admin/workspace/overviewSetmeals` | 查询起售和停售套餐的数量。 |

### 数据统计（5 个）

| 方法 | 后端路径 | 功能 |
| --- | --- | --- |
| `GET` | `/admin/report/turnoverStatistics` | 查询指定日期范围内的每日营业额。 |
| `GET` | `/admin/report/userStatistics` | 查询指定日期范围内的每日新增和累计用户数。 |
| `GET` | `/admin/report/ordersStatistics` | 查询指定日期范围内的订单量、有效订单量和完成率。 |
| `GET` | `/admin/report/top10` | 查询指定日期范围内销量排名前十的商品。 |
| `GET` | `/admin/report/export` | 生成并下载运营数据 Excel 报表。 |

## 待编写的用户端接口（25 个）

### 登录和商品浏览（7 个）

| 方法 | 后端路径 | 功能 |
| --- | --- | --- |
| `POST` | `/user/user/login` | 使用微信小程序登录凭证识别用户并发放登录令牌。 |
| `POST` | `/user/user/logout` | 提供用户端退出登录入口。 |
| `GET` | `/user/shop/status` | 查询店铺营业状态，供用户端展示。 |
| `GET` | `/user/category/list` | 按类型查询可用于点餐的菜品或套餐分类。 |
| `GET` | `/user/dish/list` | 按分类查询可点购的菜品和口味。 |
| `GET` | `/user/setmeal/list` | 按分类查询可点购的套餐。 |
| `GET` | `/user/setmeal/dish/{id}` | 按套餐 ID 查询包含的菜品及份数。 |

### 购物车（4 个）

| 方法 | 后端路径 | 功能 |
| --- | --- | --- |
| `POST` | `/user/shoppingCart/add` | 将商品加入当前用户购物车，已有相同商品时数量加一。 |
| `POST` | `/user/shoppingCart/sub` | 将匹配条目的数量减一，减到零时移除条目。 |
| `GET` | `/user/shoppingCart/list` | 查询当前用户的购物车条目。 |
| `DELETE` | `/user/shoppingCart/clean` | 清空当前用户购物车。 |

### 收货地址（7 个）

| 方法 | 后端路径 | 功能 |
| --- | --- | --- |
| `POST` | `/user/addressBook` | 为当前用户新增收货地址。 |
| `GET` | `/user/addressBook/list` | 查询当前用户保存的地址列表。 |
| `GET` | `/user/addressBook/{id}` | 按 ID 查询地址详情，用于编辑回显。 |
| `PUT` | `/user/addressBook` | 修改指定收货地址。 |
| `DELETE` | `/user/addressBook` | 按查询参数 `id` 删除地址。 |
| `PUT` | `/user/addressBook/default` | 将指定地址设为当前用户的默认地址。 |
| `GET` | `/user/addressBook/default` | 查询当前用户的默认收货地址。 |

### 下单、支付和历史订单（7 个）

| 方法 | 后端路径 | 功能 |
| --- | --- | --- |
| `POST` | `/user/order/submit` | 使用当前购物车和选定地址创建订单。 |
| `PUT` | `/user/order/payment` | 按订单号发起支付，返回小程序所需的预支付参数。 |
| `GET` | `/user/order/historyOrders` | 分页查询当前用户的历史订单，支持按状态筛选。 |
| `GET` | `/user/order/orderDetail/{id}` | 按 ID 查询当前用户的订单和商品明细。 |
| `PUT` | `/user/order/cancel/{id}` | 取消当前用户符合取消条件的订单。 |
| `POST` | `/user/order/repetition/{id}` | 将指定历史订单中的商品重新加入购物车。 |
| `GET` | `/user/order/reminder/{id}` | 就指定订单向商家发出催单提醒。 |

## 课程原始契约

请求参数和响应字段以课程导出的 JSON 为准。[管理端接口 JSON](../资料/day01/项目接口/苍穹外卖-管理端接口.json) · [用户端接口 JSON](../资料/day01/项目接口/苍穹外卖-用户端接口.json)
