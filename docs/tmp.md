┌─────────────┐
│    User     │
│  用户实体    │
├─────────────┤
│ id (PK)     │
│ username    │
│ password    │
│ email       │
│ phone       │
│ role        │
│ created_at  │
└─────────────┘
       │
       │ 1:N
       │
       ↓
┌─────────────┐         N:1         ┌─────────────┐
│  CartItem   │─────────────────────│   Product   │
│  购物车项    │                      │  商品实体    │
├─────────────┤                      ├─────────────┤
│ id (PK)     │                      │ id (PK)     │
│ user_id(FK) │                      │ name        │
│ product_id  │                      │ description │
│ quantity    │                      │ price       │
│ created_at  │                      │ stock       │
└─────────────┘                      │ category_id │
                                     │ image_url   │
       │                             │ status      │
       │ 1:N                         └─────────────┘
       │                                    │
       ↓                                    │ N:1
┌─────────────┐         1:N                │
│    Order    │─────────────┐              │
│  订单实体    │              │              ↓
├─────────────┤              │        ┌─────────────┐
│ id (PK)     │              │        │  Category   │
│ order_no    │              │        │  分类实体    │
│ user_id(FK) │              ↓        ├─────────────┤
│ total_amount│       ┌─────────────┐│ id (PK)     │
│ status      │       │  OrderItem  ││ name        │
│ created_at  │       │  订单明细    ││ parent_id   │
└─────────────┘       ├─────────────┤│ level       │
                      │ id (PK)     ││ sort_order  │
       │              │ order_id(FK)││ created_at  │
       │ 1:N          │ product_id  │└─────────────┘
       │              │ product_name│
       ↓              │ price       │
┌─────────────┐       │ quantity    │
│   Comment   │       │ subtotal    │
│  留言实体    │       └─────────────┘
├─────────────┤
│ id (PK)     │
│ product_id  │
│ user_id(FK) │
│ nickname    │
│ content     │
│ is_anonymous│
│ created_at  │
└─────────────┘