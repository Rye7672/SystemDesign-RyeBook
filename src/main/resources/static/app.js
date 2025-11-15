// 麦门图书管理系统 - 修复版 by 黑麦 (●ˊωˋ●)
console.log('🚀 系统加载中...');

const API_BASE = 'http://localhost:8080/api';
let currentUser = null;
let isAdmin = false;
let allBooks = [];

// Bootstrap 加载检查
function isBootstrapLoaded() {
    return typeof bootstrap !== 'undefined';
}

// 安全的模态框显示
function showModalSafe(modalId) {
    const modalElement = document.getElementById(modalId);
    if (!modalElement) return;

    if (isBootstrapLoaded()) {
        const modal = new bootstrap.Modal(modalElement);
        modal.show();
    } else {
        // 备用方案
        modalElement.style.display = 'block';
        modalElement.classList.add('show');
        modalElement.style.background = 'rgba(0,0,0,0.5)';
    }
}

// 页面加载完成后的初始化
document.addEventListener('DOMContentLoaded', function() {
    console.log('✅ 页面DOM加载完成');

    // 立即显示基本功能
    showLogin();

    // 测试后端连接
    testBackendConnection();

    // 延迟加载非关键功能
    setTimeout(() => {
        updateDateTime();
        setInterval(updateDateTime, 1000);
    }, 1000);
});

// 测试后端连接
async function testBackendConnection() {
    try {
        const response = await fetch('/api/health');
        const result = await response.text();
        console.log('✅ 后端连接正常:', result);
    } catch (error) {
        console.log('⚠️ 后端连接检查失败:', error.message);
    }
}

// 更新日期时间
function updateDateTime() {
    const now = new Date();
    const timeString = now.toLocaleString('zh-CN');
    const timeElement = document.getElementById('current-time');
    if (timeElement) {
        timeElement.textContent = `📅 ${timeString}`;
    }
}

// 显示通知（简化版）
function showNotification(message, type = 'info') {
    console.log(`📢 ${message}`);
    // 简单的alert替代
    if (type === 'error' || type === 'danger') {
        alert('❌ ' + message);
    } else if (type === 'success') {
        alert('✅ ' + message);
    } else {
        alert('💡 ' + message);
    }
}

// 显示登录表单
function showLogin() {
    document.getElementById('login-form').style.display = 'block';
    document.getElementById('register-form').style.display = 'none';
    document.getElementById('admin-login-form').style.display = 'none';
    updateNavActive('login');
}

// 显示注册表单
function showRegister() {
    document.getElementById('login-form').style.display = 'none';
    document.getElementById('register-form').style.display = 'block';
    document.getElementById('admin-login-form').style.display = 'none';
    updateNavActive('register');
}

// 显示管理员登录
function showAdminLogin() {
    document.getElementById('login-form').style.display = 'none';
    document.getElementById('register-form').style.display = 'none';
    document.getElementById('admin-login-form').style.display = 'block';
    updateNavActive('admin');
}

// 更新导航激活状态
function updateNavActive(activeTab) {
    const navLinks = document.querySelectorAll('.nav-link');
    navLinks.forEach(link => link.classList.remove('active'));

    if (activeTab === 'login') {
        const loginLink = document.querySelector('.nav-link[onclick="showLogin()"]');
        if (loginLink) loginLink.classList.add('active');
    } else if (activeTab === 'register') {
        const registerLink = document.querySelector('.nav-link[onclick="showRegister()"]');
        if (registerLink) registerLink.classList.add('active');
    } else if (activeTab === 'admin') {
        const adminLink = document.querySelector('.nav-link[onclick="showAdminLogin()"]');
        if (adminLink) adminLink.classList.add('active');
    }
}

// 学生登录
async function login(event) {
    if (event) event.preventDefault();

    const username = document.getElementById('login-username')?.value;
    const password = document.getElementById('login-password')?.value;

    if (!username || !password) {
        showNotification('请输入用户名和密码', 'error');
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/users/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({username, password})
        });

        const result = await response.json();

        if (result.success) {
            currentUser = result.user;
            isAdmin = false;
            showNotification(`欢迎回来，${currentUser.username}！`, 'success');
            showStudentSection();
        } else {
            showNotification(result.message, 'error');
        }
    } catch (error) {
        showNotification('登录失败，请检查网络', 'error');
    }
}

// 管理员登录
function adminLogin(event) {
    event.preventDefault();

    const username = document.getElementById('admin-username').value;
    const password = document.getElementById('admin-password').value;

    // 硬编码管理员账号 - 黑麦:7672
    if (username === '黑麦' && password === '7672') {
        currentAdmin = { username: '黑麦', role: 'admin' };
        document.getElementById('auth-section').style.display = 'none';
        document.getElementById('admin-section').style.display = 'block';

        // 加载管理员数据
        loadAdminBooks();
        loadAllBorrows();
        loadStatistics();

        // 显示图书管理
        showAdminBooks();
        alert('管理员登录成功！欢迎黑麦！');
    } else {
        // 也可以添加其他管理员账号
        alert('管理员账号或密码错误！');
    }
}

// 学生注册
async function register(event) {
    if (event) event.preventDefault();

    const username = document.getElementById('reg-username')?.value;
    const password = document.getElementById('reg-password')?.value;

    if (!username || !password) {
        showNotification('请输入学号和密码', 'error');
        return;
    }

    const userData = {
        username: username,
        password: password,
        phone: document.getElementById('reg-phone')?.value || '',
        address: document.getElementById('reg-address')?.value || ''
    };

    try {
        const response = await fetch(`${API_BASE}/users/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(userData)
        });

        const result = await response.json();

        if (result.success) {
            showNotification('注册成功！请登录', 'success');
            showLogin();
            // 清空表单
            if (document.getElementById('reg-username')) document.getElementById('reg-username').value = '';
            if (document.getElementById('reg-password')) document.getElementById('reg-password').value = '';
            if (document.getElementById('reg-phone')) document.getElementById('reg-phone').value = '';
            if (document.getElementById('reg-address')) document.getElementById('reg-address').value = '';
        } else {
            showNotification(result.message, 'error');
        }
    } catch (error) {
        showNotification('注册失败，请重试', 'error');
    }
}

// 显示学生功能区
function showStudentSection() {
    document.getElementById('auth-section').style.display = 'none';
    document.getElementById('student-section').style.display = 'block';
    document.getElementById('admin-section').style.display = 'none';

    const studentName = document.getElementById('student-name');
    if (studentName && currentUser) {
        studentName.textContent = currentUser.username;
    }

    loadBooks();
}

// 显示管理员功能区
function showAdminSection() {
    document.getElementById('auth-section').style.display = 'none';
    document.getElementById('student-section').style.display = 'none';
    document.getElementById('admin-section').style.display = 'block';

    loadAdminBooks();
}

// 退出登录
function logout() {
    currentUser = null;
    isAdmin = false;
    document.getElementById('auth-section').style.display = 'block';
    document.getElementById('student-section').style.display = 'none';
    document.getElementById('admin-section').style.display = 'none';

    // 清空表单
    const loginUser = document.getElementById('login-username');
    const loginPass = document.getElementById('login-password');
    const adminUser = document.getElementById('admin-username');
    const adminPass = document.getElementById('admin-password');

    if (loginUser) loginUser.value = '';
    if (loginPass) loginPass.value = '';
    if (adminUser) adminUser.value = '';
    if (adminPass) adminPass.value = '';

    showNotification('已安全退出系统', 'info');
}

// 加载图书列表
async function loadBooks() {
    try {
        const response = await fetch(`${API_BASE}/books`);
        allBooks = await response.json();

        const container = document.getElementById('books-container');
        if (!container) return;

        container.innerHTML = '';

        if (allBooks.length === 0) {
            container.innerHTML = '<div class="col-12 text-center py-5"><p>暂无图书数据</p></div>';
            return;
        }

        allBooks.forEach(book => {
            const bookCard = `
                <div class="col-xl-3 col-lg-4 col-md-6 mb-4">
                    <div class="card book-card h-100">
                        <img src="${book.image || 'https://via.placeholder.com/300x400/4e73df/ffffff?text=📚'}"
                             class="card-img-top book-cover" alt="${book.name}"
                             onerror="this.src='https://via.placeholder.com/300x400/4e73df/ffffff?text=📚'">
                        <div class="card-body d-flex flex-column">
                            <h5 class="card-title">${book.name}</h5>
                            <p class="card-text">${book.description || '暂无描述'}</p>
                            <div class="mt-auto">
                                <span class="badge ${book.status === 'AVAILABLE' ? 'bg-success' : 'bg-warning'}">
                                    ${book.status === 'AVAILABLE' ? '可借阅' : '已借出'}
                                </span>
                                <button class="btn btn-primary btn-sm mt-2 w-100"
                                    onclick="borrowBook(${book.id})"
                                    ${book.status !== 'AVAILABLE' ? 'disabled' : ''}>
                                    ${book.status === 'AVAILABLE' ? '立即借阅' : '不可借'}
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            `;
            container.innerHTML += bookCard;
        });

    } catch (error) {
        console.error('加载图书失败:', error);
        showNotification('加载图书失败', 'error');
    }
}

// 借阅图书
async function borrowBook(bookId) {
    const book = allBooks.find(b => b.id === bookId);
    if (!book) return;

    const address = prompt('请输入取书地址:', currentUser?.address || '');
    if (!address) {
        showNotification('请填写取书地址', 'error');
        return;
    }

    if (!confirm(`确定要借阅《${book.name}》吗？`)) {
        return;
    }

    const borrowData = {
        userId: currentUser.id,
        items: [{ book: { id: bookId }, quantity: 1 }],
        address: address,
        phone: currentUser.phone || ''
    };

    try {
        const response = await fetch(`${API_BASE}/borrow-records`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(borrowData)
        });

        const result = await response.json();

        if (result.success) {
            showNotification(`成功借阅《${book.name}》！`, 'success');
            loadBooks();
        } else {
            showNotification(result.message, 'error');
        }
    } catch (error) {
        showNotification('借阅失败', 'error');
    }
}

// 加载管理员图书
async function loadAdminBooks() {
    try {
        const response = await fetch(`${API_BASE}/admin/books`);
        const books = await response.json();

        const tbody = document.getElementById('admin-books-body');
        if (!tbody) return;

        tbody.innerHTML = '';

        books.forEach(book => {
            const row = `
                <tr>
                    <td>${book.id}</td>
                    <td>${book.name}</td>
                    <td>${book.author || '未知'}</td>
                    <td>${book.isbn || '无'}</td>
                    <td><span class="badge ${book.status === 'AVAILABLE' ? 'bg-success' : 'bg-warning'}">${book.status === 'AVAILABLE' ? '可借阅' : '已借出'}</span></td>
                    <td>
                        <button class="btn btn-warning btn-sm" onclick="editBook(${book.id})">编辑</button>
                        <button class="btn btn-danger btn-sm ms-1" onclick="deleteBook(${book.id})">删除</button>
                    </td>
                </tr>
            `;
            tbody.innerHTML += row;
        });

    } catch (error) {
        console.error('加载图书管理列表失败:', error);
        showNotification('加载图书列表失败', 'error');
    }
}

// 显示添加图书表单
function showAddBookForm() {
    showModalSafe('addBookModal');
}

// 添加图书
async function addBook() {
    const form = document.getElementById('add-book-form');
    if (!form) return;

    const formData = new FormData(form);
    const bookData = {
        name: formData.get('name'),
        description: formData.get('description'),
        isbn: formData.get('isbn'),
        author: formData.get('author'),
        publisher: formData.get('publisher'),
        publicationYear: formData.get('publicationYear') ? parseInt(formData.get('publicationYear')) : null,
        image: formData.get('image') || null,
        status: 'AVAILABLE'
    };

    if (!bookData.name || !bookData.isbn || !bookData.author) {
        showNotification('请填写必填字段', 'error');
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/admin/books`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(bookData)
        });

        if (response.ok) {
            showNotification('添加成功！', 'success');
            // 关闭模态框
            const modal = document.getElementById('addBookModal');
            if (modal) modal.style.display = 'none';
            form.reset();
            loadAdminBooks();
        } else {
            const errorText = await response.text();
            showNotification('添加失败: ' + errorText, 'error');
        }
    } catch (error) {
        showNotification('添加失败: ' + error.message, 'error');
    }
}

console.log('🎯 系统就绪! by 黑麦');