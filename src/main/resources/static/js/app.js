// 全局状态
let currentUser = null;
let currentPage = 1;
let currentCategoryId = null;
let currentProductId = null;
let categoryTree = [];

// 初始化
document.addEventListener('DOMContentLoaded', function() {
    loadCategories();
    loadProducts();
    checkLoginStatus();
    updateCartCount();
});

// API请求封装
async function apiRequest(url, options = {}) {
    try {
        const response = await fetch(url, {
            ...options,
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            }
        });
        const data = await response.json();
        return data;
    } catch (error) {
        console.error('API请求失败:', error);
        alert('网络请求失败，请检查连接');
        throw error;
    }
}

// 检查登录状态
async function checkLoginStatus() {
    const result = await apiRequest('/api/user/current');
    if (result.success) {
        currentUser = result.data;
        updateUserUI();
    }
}

// 更新用户UI
function updateUserUI() {
    const userInfo = document.getElementById('userInfo');
    const loginBtn = document.getElementById('loginBtn');
    const logoutBtn = document.getElementById('logoutBtn');
    const adminBtn = document.getElementById('adminBtn');
    
    if (currentUser) {
        userInfo.textContent = `欢迎, ${currentUser.username}`;
        loginBtn.style.display = 'none';
        logoutBtn.style.display = 'inline-block';
        
        if (currentUser.role === 'ADMIN') {
            adminBtn.style.display = 'inline-block';
        }
    } else {
        userInfo.textContent = '';
        loginBtn.style.display = 'inline-block';
        logoutBtn.style.display = 'none';
        adminBtn.style.display = 'none';
    }
}

// 加载分类
async function loadCategories() {
    const result = await apiRequest('/api/categories');
    if (result.success) {
        categoryTree = result.data || [];
        renderCategories(categoryTree);
    }
}

// 渲染分类：使用级联下拉菜单
function renderCategories(categories) {
    const categoryBar = document.querySelector('#categoryBar .container');
    if (!categoryBar) return;

    // 清空并创建“全部商品”按钮
    categoryBar.innerHTML = '';
    const allBtn = document.createElement('button');
    allBtn.className = 'category-btn active';
    allBtn.textContent = '全部商品';
    allBtn.onclick = () => {
        resetCategorySelects();
        loadProducts();
    };
    categoryBar.appendChild(allBtn);

    // 筛选区域容器
    const filterWrapper = document.createElement('div');
    filterWrapper.className = 'category-filter';

    const label = document.createElement('span');
    label.className = 'category-label';
    label.textContent = '按分类筛选:';
    filterWrapper.appendChild(label);

    const level1Select = createCategorySelect('categoryLevel1', '一级分类');
    const level2Select = createCategorySelect('categoryLevel2', '二级分类');
    const level3Select = createCategorySelect('categoryLevel3', '三级分类');

    filterWrapper.appendChild(level1Select);
    filterWrapper.appendChild(level2Select);
    filterWrapper.appendChild(level3Select);

    categoryBar.appendChild(filterWrapper);

    // 填充一级分类
    populateLevelOptions(level1Select, categories);

    // 绑定事件
    level1Select.onchange = () => {
        // 选中一级后，重置二级/三级，再填充二级
        clearSelect(level2Select, '二级分类');
        clearSelect(level3Select, '三级分类');
        const id = parseInt(level1Select.value || '0', 10);
        if (id) {
            const node = findCategoryById(id);
            if (node && node.children) {
                populateLevelOptions(level2Select, node.children);
            }
        }
        applyCategoryFilter(level1Select, level2Select, level3Select);
    };

    level2Select.onchange = () => {
        clearSelect(level3Select, '三级分类');
        const id = parseInt(level2Select.value || '0', 10);
        if (id) {
            const node = findCategoryById(id);
            if (node && node.children) {
                populateLevelOptions(level3Select, node.children);
            }
        }
        applyCategoryFilter(level1Select, level2Select, level3Select);
    };

    level3Select.onchange = () => {
        applyCategoryFilter(level1Select, level2Select, level3Select);
    };
}

function createCategorySelect(id, placeholder) {
    const select = document.createElement('select');
    select.id = id;
    select.className = 'category-select';
    clearSelect(select, placeholder);
    return select;
}

function clearSelect(select, placeholder) {
    select.innerHTML = '';
    const opt = document.createElement('option');
    opt.value = '';
    opt.textContent = placeholder;
    select.appendChild(opt);
}

function populateLevelOptions(select, nodes) {
    nodes.forEach(cat => {
        const opt = document.createElement('option');
        opt.value = cat.id;
        opt.textContent = cat.name;
        select.appendChild(opt);
    });
}

function findCategoryById(id) {
    const dfs = (list) => {
        for (const cat of list) {
            if (cat.id === id) return cat;
            if (cat.children && cat.children.length > 0) {
                const found = dfs(cat.children);
                if (found) return found;
            }
        }
        return null;
    };
    return dfs(categoryTree || []);
}

function resetCategorySelects() {
    const level1 = document.getElementById('categoryLevel1');
    const level2 = document.getElementById('categoryLevel2');
    const level3 = document.getElementById('categoryLevel3');
    if (level1) level1.selectedIndex = 0;
    if (level2) level2.selectedIndex = 0;
    if (level3) level3.selectedIndex = 0;
}

// 根据当前下拉选择应用分类筛选
function applyCategoryFilter(level1Select, level2Select, level3Select) {
    const v3 = level3Select.value;
    const v2 = level2Select.value;
    const v1 = level1Select.value;

    let targetId = null;
    if (v3) targetId = v3;
    else if (v2) targetId = v2;
    else if (v1) targetId = v1;

    // 更新“全部商品”按钮高亮状态
    document.querySelectorAll('.category-btn').forEach(btn => btn.classList.remove('active'));

    if (targetId) {
        loadProductsByCategory(targetId);
    } else {
        const allBtn = document.querySelector('.category-btn');
        if (allBtn) allBtn.classList.add('active');
        loadProducts();
    }
}

// 加载商品列表
async function loadProducts(page = 1) {
    currentPage = page;
    currentCategoryId = null;
    
    // 更新分类按钮状态
    document.querySelectorAll('.category-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    document.querySelector('.category-btn').classList.add('active');
    
    const result = await apiRequest(`/api/products?page=${page}&pageSize=12`);
    if (result.success) {
        renderProducts(result.data.list);
        renderPagination(result.data);
    }
    
    showSection('productList');
}

// 按分类加载商品
async function loadProductsByCategory(categoryId, page = 1) {
    currentPage = page;
    currentCategoryId = categoryId;
    
    const result = await apiRequest(`/api/products?categoryId=${categoryId}&page=${page}&pageSize=12`);
    if (result.success) {
        renderProducts(result.data.list);
        renderPagination(result.data);
    }
    
    showSection('productList');
}

// 搜索商品
async function searchProducts(page = 1) {
    const keyword = document.getElementById('searchInput').value.trim();
    if (!keyword) {
        loadProducts();
        return;
    }
    
    currentPage = page;
    const result = await apiRequest(`/api/products/search?keyword=${encodeURIComponent(keyword)}&page=${page}&pageSize=12`);
    if (result.success) {
        renderProducts(result.data.list);
        renderPagination(result.data);
    }
    
    showSection('productList');
}

// 渲染商品列表
function renderProducts(products) {
    const productList = document.getElementById('productList');
    productList.innerHTML = '';
    
    if (products.length === 0) {
        productList.innerHTML = '<p style="text-align:center; padding:50px; color:#999;">暂无商品</p>';
        return;
    }
    
    products.forEach(product => {
        const card = document.createElement('div');
        card.className = 'product-card';
        card.onclick = () => showProductDetail(product.id);
        
        card.innerHTML = `
            <div class="product-image">📦</div>
            <div class="product-info">
                <div class="product-name">${escapeHtml(product.name)}</div>
                <div class="product-desc">${escapeHtml(product.description || '')}</div>
                <div class="product-price">¥${product.price}</div>
                <div class="product-stock">库存: ${product.stock}</div>
                <button onclick="addToCart(${product.id}, event)" class="btn btn-primary btn-block">
                    加入购物车
                </button>
            </div>
        `;
        
        productList.appendChild(card);
    });
}

// 渲染分页
function renderPagination(data) {
    const pagination = document.getElementById('pagination');
    const totalPages = Math.ceil(data.total / data.pageSize);
    
    if (totalPages <= 1) {
        pagination.innerHTML = '';
        return;
    }
    
    let html = '';
    html += `<button ${data.page === 1 ? 'disabled' : ''} onclick="changePage(${data.page - 1})">上一页</button>`;
    
    for (let i = 1; i <= totalPages; i++) {
        if (i === 1 || i === totalPages || (i >= data.page - 2 && i <= data.page + 2)) {
            html += `<button class="${i === data.page ? 'active' : ''}" onclick="changePage(${i})">${i}</button>`;
        } else if (i === data.page - 3 || i === data.page + 3) {
            html += `<span>...</span>`;
        }
    }
    
    html += `<button ${data.page === totalPages ? 'disabled' : ''} onclick="changePage(${data.page + 1})">下一页</button>`;
    pagination.innerHTML = html;
}

// 切换页码
function changePage(page) {
    if (currentCategoryId) {
        loadProductsByCategory(currentCategoryId, page);
    } else {
        loadProducts(page);
    }
}

// 显示商品详情
async function showProductDetail(productId) {
    currentProductId = productId;
    const result = await apiRequest(`/api/products/${productId}`);
    
    if (result.success) {
        const product = result.data;
        const content = document.getElementById('productDetailContent');
        
        content.innerHTML = `
            <div class="product-image" style="height:300px; font-size:5rem;">📦</div>
            <h2>${escapeHtml(product.name)}</h2>
            <p style="color:#666; margin:10px 0;">${escapeHtml(product.description || '')}</p>
            <p style="font-size:2rem; color:#f44336; font-weight:bold; margin:15px 0;">¥${product.price}</p>
            <p>库存: ${product.stock}</p>
            <p>分类: ${escapeHtml(product.categoryName || '')}</p>
            <button onclick="addToCart(${product.id}, event)" class="btn btn-primary btn-large" style="margin-top:20px;">
                加入购物车
            </button>
        `;
        
        // 加载留言
        loadComments(productId);
        
        // 显示/隐藏匿名输入框
        if (currentUser) {
            document.getElementById('anonymousInputs').style.display = 'none';
        } else {
            document.getElementById('anonymousInputs').style.display = 'block';
            refreshCaptcha('comment');
        }
        
        document.getElementById('productDetail').style.display = 'flex';
    }
}

// 关闭商品详情
function closeProductDetail() {
    document.getElementById('productDetail').style.display = 'none';
}

// 加载留言
async function loadComments(productId, page = 1) {
    const result = await apiRequest(`/api/comments?productId=${productId}&page=${page}&pageSize=10`);
    if (result.success) {
        renderComments(result.data.list);
    }
}

// 渲染留言
function renderComments(comments) {
    const commentsList = document.getElementById('commentsList');
    
    if (comments.length === 0) {
        commentsList.innerHTML = '<p style="color:#999; padding:20px; text-align:center;">暂无留言</p>';
        return;
    }
    
    commentsList.innerHTML = comments.map(comment => `
        <div class="comment-item">
            <div class="comment-header">
                <span class="comment-author">${escapeHtml(comment.isAnonymous ? comment.nickname : comment.username)}</span>
                <span class="comment-time">${comment.createdAt}</span>
            </div>
            <div class="comment-content">${escapeHtml(comment.content)}</div>
            ${currentUser && (currentUser.id === comment.userId || currentUser.role === 'ADMIN') ? 
                `<button onclick="deleteComment(${comment.id})" class="btn btn-danger" style="margin-top:10px; font-size:0.85rem;">删除</button>` : ''}
        </div>
    `).join('');
}

// 提交留言
async function submitComment() {
    const content = document.getElementById('commentContent').value.trim();
    if (!content) {
        alert('请输入留言内容');
        return;
    }
    
    const data = {
        productId: currentProductId,
        content: content
    };
    
    if (!currentUser) {
        const nickname = document.getElementById('commentNickname').value.trim();
        const captcha = document.getElementById('commentCaptcha').value.trim();
        
        if (!nickname) {
            alert('请输入昵称');
            return;
        }
        
        if (!captcha) {
            alert('请输入验证码');
            return;
        }
        
        data.nickname = nickname;
        data.captcha = captcha;
    }
    
    const result = await apiRequest('/api/comments', {
        method: 'POST',
        body: JSON.stringify(data)
    });
    
    if (result.success) {
        alert('留言成功');
        document.getElementById('commentContent').value = '';
        if (!currentUser) {
            document.getElementById('commentNickname').value = '';
            document.getElementById('commentCaptcha').value = '';
            refreshCaptcha('comment');
        }
        loadComments(currentProductId);
    } else {
        alert(result.message || '留言失败');
    }
}

// 删除留言
async function deleteComment(commentId) {
    if (!confirm('确定要删除这条留言吗？')) return;
    
    const result = await apiRequest('/api/comments/delete', {
        method: 'POST',
        body: JSON.stringify({ commentId })
    });
    
    if (result.success) {
        alert('删除成功');
        loadComments(currentProductId);
    } else {
        alert(result.message || '删除失败');
    }
}

// 加入购物车
async function addToCart(productId, event) {
    if (event) event.stopPropagation();
    
    const result = await apiRequest('/api/cart', {
        method: 'POST',
        body: JSON.stringify({ productId, quantity: 1 })
    });
    
    if (result.success) {
        alert('已加入购物车');
        updateCartCount();
    } else {
        alert(result.message || '添加失败');
    }
}

// 更新购物车数量
async function updateCartCount() {
    const result = await apiRequest('/api/cart');
    if (result.success) {
        const count = Array.isArray(result.data) ? result.data.length : 0;
        document.getElementById('cartCount').textContent = count;
    }
}

// 显示购物车
async function showCart() {
    const result = await apiRequest('/api/cart');
    if (result.success) {
        renderCart(result.data);
        showSection('cartSection');
    }
}

// 渲染购物车
function renderCart(items) {
    const cartItems = document.getElementById('cartItems');
    const cartTotal = document.getElementById('cartTotal');
    
    if (items.length === 0) {
        cartItems.innerHTML = '<p style="text-align:center; padding:50px; color:#999;">购物车是空的</p>';
        cartTotal.textContent = '0.00';
        return;
    }
    
    let total = 0;
    cartItems.innerHTML = items.map(item => {
        const subtotal = item.productPrice * item.quantity;
        total += subtotal;
        
        return `
            <div class="cart-item">
                <div class="cart-item-image">📦</div>
                <div class="cart-item-info">
                    <div class="cart-item-name">${escapeHtml(item.productName)}</div>
                    <div class="cart-item-price">¥${item.productPrice}</div>
                </div>
                <div class="cart-item-controls">
                    <input type="number" value="${item.quantity}" min="1" max="${item.stock}" 
                           onchange="updateCartQuantity(${item.productId}, this.value)" 
                           class="quantity-input">
                    <button onclick="removeFromCart(${item.productId})" class="btn btn-danger">删除</button>
                </div>
                <div>小计: ¥${subtotal.toFixed(2)}</div>
            </div>
        `;
    }).join('');
    
    cartTotal.textContent = total.toFixed(2);
}

// 更新购物车数量
async function updateCartQuantity(productId, quantity) {
    const result = await apiRequest('/api/cart/update', {
        method: 'POST',
        body: JSON.stringify({ productId, quantity: parseInt(quantity) })
    });
    
    if (result.success) {
        showCart();
    }
}

// 从购物车删除
async function removeFromCart(productId) {
    if (!confirm('确定要删除这个商品吗？')) return;
    
    const result = await apiRequest('/api/cart/remove', {
        method: 'POST',
        body: JSON.stringify({ productId })
    });
    
    if (result.success) {
        showCart();
        updateCartCount();
    }
}

// 结算
async function checkout() {
    if (!currentUser) {
        alert('请先登录');
        showLoginModal();
        return;
    }
    
    if (!confirm('确定要提交订单吗？')) return;
    
    const result = await apiRequest('/api/orders', {
        method: 'POST'
    });
    
    if (result.success) {
        alert('订单创建成功！订单号: ' + result.data.orderNo);
        updateCartCount();
        showOrders();
    } else {
        alert(result.message || '创建订单失败');
    }
}

// 显示订单列表
async function showOrders() {
    if (!currentUser) {
        alert('请先登录');
        showLoginModal();
        return;
    }
    
    const result = await apiRequest('/api/orders');
    if (result.success) {
        renderOrders(result.data);
        showSection('ordersSection');
    }
}

// 渲染订单
function renderOrders(orders) {
    const ordersList = document.getElementById('ordersList');
    
    if (orders.length === 0) {
        ordersList.innerHTML = '<p style="text-align:center; padding:50px; color:#999;">暂无订单</p>';
        return;
    }
    
    ordersList.innerHTML = orders.map(order => `
        <div class="order-card">
            <div class="order-header">
                <div>
                    <div class="order-no">订单号: ${order.orderNo}</div>
                    <div style="color:#999; font-size:0.9rem;">下单时间: ${order.createdAt}</div>
                </div>
                <div class="order-status">${getStatusText(order.status)}</div>
            </div>
            <div class="order-items">
                ${order.items.map(item => `
                    <div class="order-item">
                        <span>${escapeHtml(item.productName)} x ${item.quantity}</span>
                        <span>¥${item.subtotal}</span>
                    </div>
                `).join('')}
            </div>
            <div style="text-align:right; margin-top:15px; font-size:1.3rem; font-weight:bold; color:#f44336;">
                总计: ¥${order.totalAmount}
            </div>
        </div>
    `).join('');
}

// 获取订单状态文本
function getStatusText(status) {
    const statusMap = {
        'PENDING': '待支付',
        'PAID': '已支付',
        'SHIPPED': '已发货',
        'COMPLETED': '已完成',
        'CANCELLED': '已取消'
    };
    return statusMap[status] || status;
}

// 显示登录模态框
function showLoginModal() {
    document.getElementById('loginModal').style.display = 'flex';
    refreshCaptcha('login');
}

// 关闭登录模态框
function closeLoginModal() {
    document.getElementById('loginModal').style.display = 'none';
}

// 切换登录/注册标签
function showTab(tab) {
    const tabs = document.querySelectorAll('.tab-btn');
    const contents = document.querySelectorAll('.tab-content');
    
    tabs.forEach(t => t.classList.remove('active'));
    contents.forEach(c => c.style.display = 'none');
    
    event.target.classList.add('active');
    document.getElementById(tab + 'Form').style.display = 'block';
}

// 刷新验证码
async function refreshCaptcha(type) {
    const result = await apiRequest('/api/captcha');
    if (result.success) {
        document.getElementById(type + 'CaptchaImg').src = result.data.image;
    }
}

// 登录
async function login(event) {
    event.preventDefault();
    
    const username = document.getElementById('loginUsername').value;
    const password = document.getElementById('loginPassword').value;
    const captcha = document.getElementById('loginCaptcha').value;
    
    const result = await apiRequest('/api/login', {
        method: 'POST',
        body: JSON.stringify({ username, password, captcha })
    });
    
    if (result.success) {
        currentUser = result.data.user;
        updateUserUI();
        closeLoginModal();
        alert('登录成功');
        updateCartCount();
    } else {
        alert(result.message || '登录失败');
        refreshCaptcha('login');
    }
}

// 注册
async function register(event) {
    event.preventDefault();
    
    const username = document.getElementById('regUsername').value;
    const password = document.getElementById('regPassword').value;
    const email = document.getElementById('regEmail').value;
    
    const result = await apiRequest('/api/register', {
        method: 'POST',
        body: JSON.stringify({ username, password, email })
    });
    
    if (result.success) {
        alert('注册成功，请登录');
        showTab('login');
    } else {
        alert(result.message || '注册失败');
    }
}

// 登出
async function logout() {
    const result = await apiRequest('/api/logout', { method: 'POST' });
    if (result.success) {
        currentUser = null;
        updateUserUI();
        alert('已登出');
        loadProducts();
    }
}

// 显示管理员后台
function showAdminPanel() {
    if (!currentUser || currentUser.role !== 'ADMIN') {
        alert('无权访问');
        return;
    }
    
    document.getElementById('adminPanel').style.display = 'flex';
    showAdminTab('users');
}

// 关闭管理员后台
function closeAdminPanel() {
    document.getElementById('adminPanel').style.display = 'none';
}

// 显示管理员标签
async function showAdminTab(tab) {
    const tabs = document.querySelectorAll('#adminPanel .tab-btn');
    tabs.forEach(t => t.classList.remove('active'));
    event.target.classList.add('active');
    
    const content = document.getElementById('adminContent');
    
    switch(tab) {
        case 'users':
            await loadAdminUsers(content);
            break;
        case 'products':
            await loadAdminProducts(content);
            break;
        case 'orders':
            await loadAdminOrders(content);
            break;
        case 'comments':
            await loadAdminComments(content);
            break;
    }
}

// 加载管理员用户列表
async function loadAdminUsers(content) {
    const result = await apiRequest('/api/admin/users');
    if (result.success) {
        content.innerHTML = `
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>用户名</th>
                        <th>邮箱</th>
                        <th>角色</th>
                        <th>注册时间</th>
                    </tr>
                </thead>
                <tbody>
                    ${result.data.map(user => `
                        <tr>
                            <td>${user.id}</td>
                            <td>${escapeHtml(user.username)}</td>
                            <td>${escapeHtml(user.email || '')}</td>
                            <td>${user.role}</td>
                            <td>${user.createdAt}</td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    }
}

// 加载管理员商品列表
async function loadAdminProducts(content) {
    const result = await apiRequest('/api/admin/products');
    if (result.success) {
        content.innerHTML = `
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>商品名称</th>
                        <th>价格</th>
                        <th>库存</th>
                        <th>状态</th>
                        <th>创建时间</th>
                    </tr>
                </thead>
                <tbody>
                    ${result.data.map(product => `
                        <tr>
                            <td>${product.id}</td>
                            <td>${escapeHtml(product.name)}</td>
                            <td>¥${product.price}</td>
                            <td>${product.stock}</td>
                            <td>${product.status}</td>
                            <td>${product.createdAt}</td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    }
}

// 加载管理员订单列表
async function loadAdminOrders(content) {
    const result = await apiRequest('/api/admin/orders');
    if (result.success) {
        content.innerHTML = `
            <table>
                <thead>
                    <tr>
                        <th>订单号</th>
                        <th>用户</th>
                        <th>金额</th>
                        <th>状态</th>
                        <th>创建时间</th>
                    </tr>
                </thead>
                <tbody>
                    ${result.data.map(order => `
                        <tr>
                            <td>${order.orderNo}</td>
                            <td>${escapeHtml(order.username)}</td>
                            <td>¥${order.totalAmount}</td>
                            <td>${getStatusText(order.status)}</td>
                            <td>${order.createdAt}</td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    }
}

// 加载管理员留言列表
async function loadAdminComments(content) {
    const result = await apiRequest('/api/admin/comments');
    if (result.success) {
        content.innerHTML = `
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>商品</th>
                        <th>用户</th>
                        <th>内容</th>
                        <th>时间</th>
                        <th>操作</th>
                    </tr>
                </thead>
                <tbody>
                    ${result.data.map(comment => `
                        <tr>
                            <td>${comment.id}</td>
                            <td>${escapeHtml(comment.productName)}</td>
                            <td>${escapeHtml(comment.isAnonymous ? comment.nickname : comment.username)}</td>
                            <td>${escapeHtml(comment.content.substring(0, 50))}...</td>
                            <td>${comment.createdAt}</td>
                            <td>
                                <button onclick="deleteCommentAdmin(${comment.id})" class="btn btn-danger">删除</button>
                            </td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
    }
}

// 管理员删除留言
async function deleteCommentAdmin(commentId) {
    if (!confirm('确定要删除这条留言吗？')) return;
    
    const result = await apiRequest('/api/comments/delete', {
        method: 'POST',
        body: JSON.stringify({ commentId })
    });
    
    if (result.success) {
        alert('删除成功');
        showAdminTab('comments');
    } else {
        alert(result.message || '删除失败');
    }
}

// 显示指定区域
function showSection(sectionId) {
    const sections = ['productList', 'cartSection', 'ordersSection'];
    sections.forEach(id => {
        const element = document.getElementById(id);
        if (element) {
            element.style.display = id === sectionId ? 'block' : 'none';
        }
    });
    
    if (sectionId === 'productList') {
        document.getElementById('pagination').style.display = 'flex';
    } else {
        document.getElementById('pagination').style.display = 'none';
    }
}

// HTML转义（防XSS）
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}
