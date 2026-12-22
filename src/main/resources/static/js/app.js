//让前端调用后端接口
const { createApp } = Vue;

axios.defaults.withCredentials = true;

// 统一处理后端返回：code 不是 200 就提示错误
axios.interceptors.response.use(
    function (response) {
        const body = response.data;
        if (body && typeof body.code !== 'undefined' && body.code !== 200) {
            ElementPlus.ElMessage.error(body.msg || '操作失败');
            return Promise.reject(new Error(body.msg || '操作失败'));
        }
        return body && typeof body.code !== 'undefined' ? body.data : body;
    },
    function (error) {
        ElementPlus.ElMessage.error('请求失败，请检查后端是否启动');
        return Promise.reject(error);
    }
);

window.addEventListener('unhandledrejection', function (event) {
    event.preventDefault();
});

const app = createApp({
    data() {
        return {
            currentUser: null,
            authTab: 'login',
            loginForm: {
                username: '',
                password: ''
            },
            registerForm: {
                username: '',
                password: '',
                nickname: '',
                role: 'USER'
            },
            activeView: '',
            search: {
                keyword: '',
                category: ''
            },
            recipes: [],
            myRecipes: [],
            pendingRecipes: [],
            myOrders: [],
            chefOrders: [],
            notifications: [],
            selectedRecipe: null,
            recipeDetailVisible: false,
            recipeFormVisible: false,
            recipeForm: {
                id: null,
                title: '',
                category: '家常菜',
                summary: '',
                ingredients: '',
                steps: ''
            },
            orderDialogVisible: false,
            orderRecipe: null,
            orderRemark: '',
            timer: null
        };
    },

    computed: {
        unreadCount() {
            return this.notifications.filter(function (item) {
                return item.isRead === 0;
            }).length;
        }
    },

    mounted() {
        // 页面打开时，检查是否已经登录过
        this.loadMe();

        // 每 10 秒刷新一次消息，厨师才能及时收到新订单提醒
        this.timer = setInterval(() => {
            if (this.currentUser && document.visibilityState === 'visible') {
                this.loadNotifications();
            }
        }, 10000);
    },

    beforeUnmount() {
        if (this.timer) {
            clearInterval(this.timer);
        }
    },

    methods: {
        async loadMe() {
            const user = await axios.get('/api/auth/me');
            if (user) {
                this.currentUser = user;
                this.afterLogin();
            }
        },

        async login() {
            if (!this.loginForm.username || !this.loginForm.password) {
                ElementPlus.ElMessage.warning('请输入用户名和密码');
                return;
            }
            const user = await axios.post('/api/auth/login', this.loginForm);
            this.currentUser = user;
            ElementPlus.ElMessage.success('登录成功');
            this.afterLogin();
        },

        async register() {
            if (!this.registerForm.username || !this.registerForm.password) {
                ElementPlus.ElMessage.warning('用户名和密码不能为空');
                return;
            }
            await axios.post('/api/auth/register', this.registerForm);
            ElementPlus.ElMessage.success('注册成功，请登录');
            this.loginForm.username = this.registerForm.username;
            this.loginForm.password = '';
            this.authTab = 'login';
        },

        async logout() {
            await axios.post('/api/auth/logout');
            this.currentUser = null;
            this.notifications = [];
        },

        afterLogin() {
            if (this.currentUser.role === 'USER') {
                this.activeView = 'recipes';
                this.loadRecipes();
                this.loadMyOrders();
            } else if (this.currentUser.role === 'CHEF') {
                this.activeView = 'myRecipes';
                this.loadMyRecipes();
                this.loadChefOrders();
            } else if (this.currentUser.role === 'ADMIN') {
                this.activeView = 'pending';
                this.loadPending();
            }
            this.loadNotifications();
        },

        switchView(view) {
            this.activeView = view;
            if (view === 'recipes') {
                this.loadRecipes();
            } else if (view === 'orders') {
                this.loadMyOrders();
            } else if (view === 'myRecipes') {
                this.loadMyRecipes();
            } else if (view === 'chefOrders') {
                this.loadChefOrders();
            } else if (view === 'pending') {
                this.loadPending();
            } else if (view === 'notifications') {
                this.loadNotifications();
            }
        },

        // 普通用户：搜索菜谱
        async loadRecipes() {
            const params = {};
            const keyword = (this.search.keyword || '').trim();
            if (keyword) {
                params.keyword = keyword;
            }
            if (this.search.category) {
                params.category = this.search.category;
            }
            this.recipes = await axios.get('/api/recipes', { params: params });
        },

        // 厨师：我的菜谱
        async loadMyRecipes() {
            this.myRecipes = await axios.get('/api/recipes/mine');
        },

        // 管理员：待审核菜谱
        async loadPending() {
            this.pendingRecipes = await axios.get('/api/recipes/pending');
        },

        // 普通用户：我的订单
        async loadMyOrders() {
            this.myOrders = await axios.get('/api/orders/my');
        },

        // 厨师：收到的订单
        async loadChefOrders() {
            this.chefOrders = await axios.get('/api/orders/chef');
        },

        // 所有角色：消息通知
        async loadNotifications() {
            if (!this.currentUser) {
                return;
            }
            this.notifications = await axios.get('/api/notifications');
        },

        showRecipe(recipe) {
            this.selectedRecipe = recipe;
            this.recipeDetailVisible = true;
        },

        openRecipeForm(recipe) {
            if (recipe) {
                this.recipeForm = {
                    id: recipe.id,
                    title: recipe.title,
                    category: recipe.category,
                    summary: recipe.summary || '',
                    ingredients: recipe.ingredients,
                    steps: recipe.steps
                };
            } else {
                this.recipeForm = {
                    id: null,
                    title: '',
                    category: '家常菜',
                    summary: '',
                    ingredients: '',
                    steps: ''
                };
            }
            this.recipeFormVisible = true;
        },

        // 厨师新增或修改菜谱
        async saveRecipe() {
            if (!this.recipeForm.title.trim()) {
                ElementPlus.ElMessage.warning('请输入菜谱名称');
                return;
            }
            if (!this.recipeForm.ingredients.trim() || !this.recipeForm.steps.trim()) {
                ElementPlus.ElMessage.warning('食材和做法不能为空');
                return;
            }

            const payload = {
                title: this.recipeForm.title.trim(),
                category: this.recipeForm.category,
                summary: this.recipeForm.summary,
                ingredients: this.recipeForm.ingredients,
                steps: this.recipeForm.steps
            };

            if (this.recipeForm.id) {
                await axios.put('/api/recipes/' + this.recipeForm.id, payload);
                ElementPlus.ElMessage.success('菜谱修改成功');
            } else {
                await axios.post('/api/recipes', payload);
                ElementPlus.ElMessage.success('菜谱已提交，等待管理员审核');
            }

            this.recipeFormVisible = false;
            this.loadMyRecipes();
        },

        async deleteRecipe(recipe) {
            if (!confirm('确定删除菜谱《' + recipe.title + '》吗？')) {
                return;
            }
            await axios.delete('/api/recipes/' + recipe.id);
            ElementPlus.ElMessage.success('删除成功');
            this.loadMyRecipes();
        },

        // 管理员审核菜谱
        async reviewRecipe(recipe, status) {
            if (status === 2 && !confirm('确定拒绝菜谱《' + recipe.title + '》吗？')) {
                return;
            }
            await axios.put('/api/recipes/' + recipe.id + '/review', null, {
                params: { status: status }
            });
            ElementPlus.ElMessage.success(status === 1 ? '审核通过' : '已拒绝');
            this.loadPending();
        },

        openOrder(recipe) {
            this.orderRecipe = recipe;
            this.orderRemark = '';
            this.orderDialogVisible = true;
        },

        // 买家下单
        async submitOrder() {
            if (!this.orderRecipe) {
                return;
            }
            await axios.post('/api/orders', {
                recipeId: this.orderRecipe.id,
                remark: this.orderRemark
            });
            ElementPlus.ElMessage.success('下单成功，等待厨师接单');
            this.orderDialogVisible = false;
            this.loadMyOrders();
        },

        // 厨师接单、拒绝、完成
        async updateOrder(order, status) {
            await axios.put('/api/orders/' + order.id + '/status', null, {
                params: { status: status }
            });
            ElementPlus.ElMessage.success('订单已处理');
            this.loadChefOrders();
        },

        async markRead(item) {
            await axios.put('/api/notifications/' + item.id + '/read');
            this.loadNotifications();
        },

        async markAllRead() {
            await axios.put('/api/notifications/read-all');
            this.loadNotifications();
        },

        roleLabel(role) {
            if (role === 'USER') {
                return '普通用户';
            }
            if (role === 'CHEF') {
                return '厨师';
            }
            if (role === 'ADMIN') {
                return '管理员';
            }
            return role;
        },

        recipeStatusText(status) {
            if (status === 0) {
                return '待审核';
            }
            if (status === 1) {
                return '已发布';
            }
            if (status === 2) {
                return '已拒绝';
            }
            return '未知';
        },

        recipeTagType(status) {
            if (status === 0) {
                return 'warning';
            }
            if (status === 1) {
                return 'success';
            }
            if (status === 2) {
                return 'danger';
            }
            return 'info';
        },

        orderStatusText(status) {
            if (status === 0) {
                return '待接单';
            }
            if (status === 1) {
                return '已接单';
            }
            if (status === 2) {
                return '已完成';
            }
            if (status === 3) {
                return '已拒绝';
            }
            return '未知';
        },

        orderTagType(status) {
            if (status === 0) {
                return 'warning';
            }
            if (status === 1) {
                return 'primary';
            }
            if (status === 2) {
                return 'success';
            }
            if (status === 3) {
                return 'danger';
            }
            return 'info';
        }
    }
});

app.use(ElementPlus, { locale: ElementPlusLocaleZhCn });
app.mount('#app');