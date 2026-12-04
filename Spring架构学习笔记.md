# Spring 架构学习笔记

> 一句话总纲：**Spring 就是一个"对象管理者 + 连接器"。它的核心工作是帮你创建对象、把对象之间需要的依赖连接起来，并在对象执行前后替你插入事务、日志这类通用逻辑。** 其余部分（MVC、JDBC、事务）都是在这个基础上扩展出来的。

---

## 目录

- [第一部分：Spring 架构详解](#第一部分spring-架构详解)
- [第二部分：接口引用与多态 —— `private OrderDao orderDao = new OrderDaoImpl();` 详解](#第二部分接口引用与多态)

---

# 第一部分：Spring 架构详解

按"为什么 → 核心机制 → 分层 → 一次请求的全过程"的顺序讲解。

## 一、先搞清楚 Spring 解决什么问题

没有 Spring 的时候，你的 Service 大概这样写：

```java
public class OrderServiceImpl {
    // 问题1：硬编码具体实现，编译期就耦合死了
    private OrderDao orderDao = new OrderDaoImpl();

    public void createOrder(Order o) {
        try {
            conn.setAutoCommit(false);      // 问题2：事务代码到处重复
            orderDao.insert(o);
            conn.commit();
        } catch (Exception e) {
            conn.rollback();
        }
    }
}
```

三个问题：

1. **耦合**：想要换成 `OrderDaoMockImpl` 或者加上缓存代理，就必须修改源码并重新编译。
2. **样板代码**：事务、日志、权限这些和业务无关的代码散落在每个方法里。
3. **对象管理混乱**：谁创建、什么时候创建、创建几个、什么时候销毁，全靠手写。

Spring 对应的三条解决思路，就是它的三大支柱：

| 问题 | Spring 的答案 |
|---|---|
| 耦合 | **IoC / DI**（控制反转 / 依赖注入） |
| 样板代码 | **AOP**（面向切面编程） |
| 对象管理 | **IoC 容器**（Bean 的生命周期管理） |

## 二、核心：IoC 与 DI（这是 Spring 最核心的概念）

### 1. 什么叫"控制反转"

- **控制**：指"创建对象、决定依赖谁"的控制权。
- **反转**：这个控制权从**你的代码**手里，反转到了**Spring 容器**手里。

以前是 `new OrderDaoImpl()` —— 你自己创建。现在你只声明"我需要一个 OrderDao"，容器在启动时创建好，再交给你。

```java
@Service
public class OrderServiceImpl {

    @Autowired
    private OrderDao orderDao;   // 我没 new，容器塞给我的

    public void createOrder(Order o) {
        orderDao.insert(o);
    }
}
```

### 2. DI 是 IoC 的实现手段

- **IoC 是思想**（谁来控制对象）。
- **DI 是具体做法**（通过构造器 / setter / 字段，把依赖"注入"进来）。

三种注入方式，以及为什么推荐构造器注入：

```java
// ① 构造器注入（推荐：依赖不可变、便于单测、能暴露循环依赖）
@Service
public class A {
    private final B b;
    public A(B b) { this.b = b; }
}

// ② Setter 注入（可选依赖）
@Autowired
public void setB(B b) { this.b = b; }

// ③ 字段注入（最常见，但不利于单测，且隐藏依赖）
@Autowired
private B b;
```

> 关键认知：**你写的 `@Service`、`@Repository`、`@Controller` 只是给类贴了一个标签；真正把这些类变成对象、并把它们连接起来的是容器。**

## 三、IoC 容器：Bean 的一生

### 1. 两个容器接口

- `BeanFactory`：最底层的容器，提供 `getBean()`，**默认懒加载**。
- `ApplicationContext`：继承 `BeanFactory`，是实际使用的容器。多了：事件发布、国际化、资源加载、自动注册 `BeanPostProcessor`，并且**默认在启动时就创建好所有单例**（这样配置错了能立刻发现）。

### 2. BeanDefinition —— 容器的"图纸"

容器并不是直接保存 `new` 出来的对象，而是先保存一份"图纸"：类名、作用域、是否懒加载、初始化方法、依赖了谁……这份图纸就是 `BeanDefinition`。

所以你写 `@Component` 或 `<bean>` 的时候，本质是在**往容器里注册一张图纸**；容器再根据图纸批量创建对象。

### 3. Bean 的完整生命周期

```
① 实例化            new OrderServiceImpl()           ← 构造器被调用
② 属性填充          populateBean：@Autowired 注入依赖
③ Aware 回调        BeanNameAware / BeanFactoryAware / ApplicationContextAware
④ 前置处理          BeanPostProcessor.postProcessBeforeInitialization
⑤ 初始化            @PostConstruct → InitializingBean.afterPropertiesSet → init-method
⑥ 后置处理          BeanPostProcessor.postProcessAfterInitialization  ★ AOP 代理在这里生成
⑦ 就绪              放入单例池 singletonObjects，可以被 getBean 拿到
⑧ 容器关闭           @PreDestroy → DisposableBean.destroy → destroy-method
```

**第 ⑥ 步是整个 Spring 最关键的位置**：`@Transactional`、`@Async`、`@Cacheable` 之所以能起作用，就是因为容器在这一步用**动态代理**把原对象包装了一层。你拿到手的其实不是原对象，而是它的代理（proxy）。

### 4. 作用域

| 作用域 | 含义 |
|---|---|
| `singleton` | **默认**。整个容器一份 |
| `prototype` | 每次 `getBean` 都新建一个 |
| `request` / `session` | Web 环境下，每个请求 / 会话一份 |
| `application` | 整个 ServletContext 一份 |

> 注意：单例 Bean 里不要放"每个用户不同"的可变状态（比如 `private User currentUser`），否则会有并发问题。这是新手常见错误。

### 5. 循环依赖与三级缓存

A 依赖 B、B 依赖 A，容器怎么处理？

- `singletonObjects`：成品池（一级缓存）
- `earlySingletonObjects`：半成品池（二级缓存）
- `singletonFactories`：对象工厂池（三级缓存）

**构造器注入的循环依赖无法解决**（对象还没 new 出来，没法提前暴露引用），字段 / setter 注入的可以。Spring Boot 2.6+ 默认禁止循环依赖。

## 四、AOP：横切关注点

### 1. 为什么需要 AOP

日志、事务、权限、缓存这些逻辑，会**横切**过所有业务方法。如果写在业务里，代码会变得难以维护。

AOP 的思路是：把这段逻辑抽成一个"切面"，在**方法执行前后自动织入**。

### 2. 五个术语（一定要分清）

| 术语 | 含义 | 例子 |
|---|---|---|
| **切面 Aspect** | 横切逻辑的模块 | 事务管理器类 |
| **连接点 JoinPoint** | 程序执行中可插入的点 | 某个方法被调用时 |
| **切点 Pointcut** | 用表达式选中哪些连接点 | `execution(* com.xxx.service.*.*(..))` |
| **通知 Advice** | 在切点上做什么、什么时候做 | `@Before` / `@After` / `@Around` |
| **织入 Weaving** | 把切面接到目标对象上的过程 | 生成代理对象 |

关系：**切点规定"在哪里"，通知规定"做什么"，切面把两者打包，织入负责执行。**

### 3. 底层实现

- 目标类**有接口** → 默认 **JDK 动态代理**（`Proxy.newProxyInstance`，生成实现同一接口的类）
- **没有接口** → **CGLIB**（生成子类并重写方法）
- Spring Boot 2.x 起默认全部用 CGLIB（`proxyTargetClass=true`）

### 4. 一个必须记住的坑

```java
@Service
public class OrderService {
    public void a() { b(); }          // 同类内部调用，直接 this.b()，不走代理
    @Transactional
    public void b() { /* 事务不生效！ */ }
}
```

原因：调用 `a()` 时，你进入了代理，但代理内部 `this.b()` 是**原对象的调用**，不再经过代理。解决办法：注入自己（`@Lazy`）、拆到另一个类、或者用 `AopContext.currentProxy()`。

## 五、Spring 的模块架构（分层视角）

```
┌──────────────────────────────────────────────────────┐
│  Web 层        spring-web / spring-webmvc / websocket │  ← Spring MVC
├──────────────────────────────────────────────────────┤
│  数据访问层    spring-jdbc / spring-tx / spring-orm   │  ← JdbcTemplate、事务、MyBatis 整合
├──────────────────────────────────────────────────────┤
│  核心容器      spring-context  (ApplicationContext)   │
│                spring-beans    (Bean 定义与创建)       │
│                spring-core     (IoC 基础、反射工具)    │
│                spring-expression (SpEL 表达式)        │
├──────────────────────────────────────────────────────┤
│  AOP           spring-aop / spring-aspects            │
├──────────────────────────────────────────────────────┤
│  其他          spring-test / spring-jms / ...         │
└──────────────────────────────────────────────────────┘
```

**依赖方向永远是自上而下**：Web 依赖容器，容器不依赖 Web。这就是为什么 `@Service` 可以完全不知道自己在 Web 环境里运行。

## 六、Spring 的分层思想

标准分层是：

```
浏览器
  │  HTTP 请求，比如 /orders/list
  ▼
DispatcherServlet（前端控制器，唯一切入点）
  ▼
Controller 层   @Controller / @RestController   只做：接参数、调 Service、返回结果
  ▼
Service 层      @Service                        只做：业务规则、事务边界
  ▼
Mapper/DAO 层   @Mapper / @Repository           只做：和数据库打交道
  ▼
MySQL
```

**分层的真正意义不是"分文件夹"，而是"依赖倒置"**：

- Controller 依赖 `OrderService` **接口**，不依赖实现类。
- Service 依赖 `OrderMapper` **接口**，不依赖具体 SQL 实现。
- 谁来实现？容器在启动时通过依赖注入把实现类注入进来。

这样替换实现（加缓存、换数据库、写单测 mock）时不用改上层代码。

注解速查：

| 注解 | 语义 | 用在 |
|---|---|---|
| `@Component` | 通用组件 | 任意类 |
| `@Controller` / `@RestController` | 控制器 | 表现层 |
| `@Service` | 业务逻辑 | 服务层 |
| `@Repository` | 数据访问（额外：把 SQL 异常翻译成 Spring 的 DataAccessException） | 持久层 |
| `@Autowired` / `@Resource` / `@Inject` | 注入 | 字段 / 构造器 / setter |
| `@Configuration` + `@Bean` | Java 配置，手动注册一个 Bean | 配置类 |
| `@ComponentScan` | 组件扫描，告诉容器去哪里找 `@Component` | 入口类 |

## 七、Spring MVC：一次请求到底走了哪些环节

以 `/orders/list` 为例：

```
1. 请求 → DispatcherServlet
      （web.xml 中 url-pattern 配置为 "/"，或注解方式注册）
2. DispatcherServlet 问 HandlerMapping：
      "/orders/list 该谁处理？"
   HandlerMapping 返回 HandlerExecutionChain
      （= 目标 Controller 方法 + 拦截器链）
3. DispatcherServlet 用 HandlerAdapter 去调用这个 handler
4. 参数绑定：@RequestParam / @PathVariable / @RequestBody
      @RequestBody 由 HttpMessageConverter（Jackson）把 JSON 转成对象
5. Controller 方法执行，返回
      - 返回 String / ModelAndView → 走视图解析
      - @ResponseBody / @RestController → 直接写 JSON
6. ViewResolver 解析逻辑视图名 → 真实路径
      例如 "orders/list" → /WEB-INF/jsp/orders/list.jsp
7. 视图渲染，响应浏览器
```

九个核心组件里，重点记住 **DispatcherServlet、HandlerMapping、HandlerAdapter、ViewResolver、HttpMessageConverter** 这五个。

> **为什么要 DispatcherServlet 这个"前端控制器"？**
> 因为如果每个请求都靠 Servlet 一对一映射，公共逻辑（编码、异常、拦截）就得重复写。把入口收敛成一个，所有请求都经过它，就能在最外层统一处理，这就是"前端控制器模式"。

## 八、Spring + MyBatis + 事务：四个关键组件

```java
@Configuration
@MapperScan("com.xxx.mapper")                       // 扫描 Mapper 接口，生成代理
public class MyBatisConfig {

    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource ds) throws Exception {
        SqlSessionFactoryBean f = new SqlSessionFactoryBean();
        f.setDataSource(ds);
        return f.getObject();
    }

    @Bean
    public DataSourceTransactionManager txManager(DataSource ds) {
        return new DataSourceTransactionManager(ds);
    }
}
```

四个组件的作用：

1. **`SqlSessionFactoryBean`** —— 帮 MyBatis 创建 `SqlSessionFactory`，同时把 `DataSource` 交给它。
2. **`@MapperScan` / `MapperScannerConfigurer`** —— 你写的 `OrderMapper` 只是一个接口！容器扫描到它后，用 **JDK 动态代理** 生成实现类并注册成 Bean。所以你在 Service 里 `@Autowired` 的 `orderMapper`，本质是一个代理对象。
3. **`SqlSessionTemplate`** —— 线程安全的 `SqlSession` 包装，保证并发下每个线程有自己的 `SqlSession`，并且能和 Spring 事务共享同一个连接。
4. **`DataSourceTransactionManager` + `@EnableTransactionManagement`** —— 提供 `@Transactional` 的能力。

### `@Transactional` 的本质

它就是一个 AOP 切面，流程是：

```
代理拦截方法
  → 从 ThreadLocal 取当前线程绑定的 Connection
  → 没有就新建并 setAutoCommit(false)，绑定到 ThreadLocal
  → 执行业务代码（Mapper 用的是同一个连接）
  → 正常结束 commit，抛 RuntimeException 则 rollback
  → 解绑、关闭
```

所以关键结论：**事务能生效的前提是"同一个线程 + 同一个连接"**，这也是为什么 `@Transactional` 方法内部用 `new Thread` 起线程去做数据库操作，事务是管不到的。

常用属性：

| 属性 | 说明 |
|---|---|
| `propagation` | 传播行为。`REQUIRED`（默认，有就加入）、`REQUIRES_NEW`（挂起外层，开新事务）、`NESTED`（保存点） |
| `isolation` | 隔离级别 |
| `rollbackFor` | **默认只对 `RuntimeException` 回滚**！受检异常不会回滚，必须显式写 `rollbackFor = Exception.class` |
| `readOnly` | 只读优化 |
| `timeout` | 超时秒数 |

## 九、配置方式的演进

| 阶段 | 写法 | 特点 |
|---|---|---|
| Spring 1.x | `applicationContext.xml` 里写 `<bean>` | 集中、直观，但巨长 |
| Spring 2.5 | `@Component` + `<context:component-scan>` | 注解声明，XML 管扫描 |
| Spring 3.0 | `@Configuration` + `@Bean`（Java Config） | 用 Java 代码代替 XML，可类型安全 |
| Spring Boot | `@SpringBootApplication` + starter + 自动配置 | 零 XML，内嵌 Tomcat，约定优于配置 |

**本质没变**：都是往容器里注册 `BeanDefinition`。XML、注解、Java Config 只是三种"填图纸"的方式。

`@SpringBootApplication` 其实就是三合一：

```java
@SpringBootConfiguration   // ≈ @Configuration
@EnableAutoConfiguration   // 按 classpath 依赖自动装配（Spring Boot 的魔法所在）
@ComponentScan             // 从当前包往下扫描
```

## 十、把整张图串起来

```
                    ┌─────────────────────────────┐
   浏览器  ────────►│  DispatcherServlet          │  ← 统一入口
                    └──────────┬──────────────────┘
                               │ HandlerMapping / HandlerAdapter
                    ┌──────────▼──────────────────┐
                    │  @Controller                │  表现层：参数、视图
                    └──────────┬──────────────────┘
                               │ @Autowired（DI）
                    ┌──────────▼──────────────────┐
                    │  @Service  ← 事务边界        │  业务层：规则
                    │     │                       │
                    │     └── @Transactional(AOP) │
                    └──────────┬──────────────────┘
                               │ @Autowired（DI）
                    ┌──────────▼──────────────────┐
                    │  @Mapper（JDK 动态代理）     │  持久层：SQL
                    └──────────┬──────────────────┘
                               ▼
                              MySQL

   贯穿全程：ApplicationContext 容器负责创建所有对象并注入依赖
```

## 十一、学习顺序建议

不要一上来就啃源码。按这个顺序，每步都能跑起来：

1. **手写一个不用 Spring 的版本**：`new Service()` → `new Dao()`，感受耦合。
2. **改成 XML 配置**：`<bean id="orderDao" class="..."/>`，`ref` 注入。体会"容器创建"。
3. **改成注解**：`@Service` + `@Autowired` + 组件扫描。体会"差别只是声明方式"。
4. **动手验证 AOP**：写一个 `@Around` 打印方法耗时，再故意在一个类内部调用 `@Transactional` 方法，观察事务失效。
5. **最后看 Spring MVC 流程**：在 `DispatcherServlet#doDispatch` 里打日志，或者直接调试一次请求。

**三个最容易考、也最容易错的点：**

1. **IoC 是思想，DI 是实现手段**（别把两者混为一谈）。
2. **AOP 靠动态代理实现，所以同类内部调用会失效**（`@Transactional` / `@Cacheable` / `@Async` 都会遇到这个问题）。
3. **`@Transactional` 默认只回滚 `RuntimeException`**，且事务绑定在 ThreadLocal 上。

---

# 第二部分：接口引用与多态

—— `private OrderDao orderDao = new OrderDaoImpl();` 这行代码为什么"左边类名和右边 new 的东西不一样"

这是 **Java 的"多态"**，不是 Spring 的东西。搞懂它，后面 DI 才能真正看懂。

## 一句话解释

**等号左边写的是"接口"，右边 new 的是"实现类"。变量声明成接口类型，但实际装的是实现类的对象。**

```java
private OrderDao orderDao = new OrderDaoImpl();
//     └──类型：OrderDao（接口）┘   └──实际对象：OrderDaoImpl（实现类）
```

这在 Java 里完全合法，规则就是：**接口类型的变量，可以指向任何"实现了这个接口"的类的对象。**

## 类比理解

左边像你**招聘时写的岗位要求**："我要一个会做菜的人（Chef 接口）"。
右边是**实际来上班的人**："中餐厨师（ChineseChef）"。

只要这个人满足"会做菜"这个要求（实现了接口），他就能站在这个岗位上。明天来了个西餐厨师（WesternChef，也实现了 Chef），照样能顶这个岗——岗位要求（变量类型）不用变。

## 用最小例子验证一下

```java
// 接口：只规定"有什么能力"，不写具体怎么做
public interface OrderDao {
    void insert(Order o);
}

// 实现类 1：存到 MySQL
public class OrderDaoImpl implements OrderDao {
    public void insert(Order o) { System.out.println("插入到MySQL"); }
}

// 实现类 2：存到内存（比如测试时用）
public class MockOrderDaoImpl implements OrderDao {
    public void insert(Order o) { System.out.println("存到内存"); }
}
```

然后这样用：

```java
OrderDao dao = new OrderDaoImpl();     // 变量类型是接口，装的是实现1
dao.insert(o);                         // 打印：插入到MySQL

dao = new MockOrderDaoImpl();          // 换个实现塞进去，也合法！
dao.insert(o);                         // 打印：存到内存
```

注意两点：

1. **调用 `dao.insert(o)` 时，执行的是"右边那个对象"的方法**，不是接口的方法（接口里根本没有方法体）。
2. `dao` 这个变量的类型始终是 `OrderDao`，但里面装的对象可以随时换成任何实现类。**同一行调用代码，行为却变了**——这就是多态。

## 为什么要"左边写接口，右边写实现"？

直接写成下面这样编译也完全没问题：

```java
private OrderDaoImpl orderDao = new OrderDaoImpl();   // 左边也用实现类
```

但这样写的坏处是：**你把自己焊死在了实现类上**。

- 如果左边写 `OrderDao`（接口），哪天想换数据库、想加缓存代理，只需要换等号右边 `new` 的东西，**下面所有用到 `orderDao` 的代码一行都不用改**——因为它们只认识接口规定的方法。
- 如果左边写 `OrderDaoImpl`，那就等于向全世界宣布"我只认这个具体类"，想换就得改所有引用它的地方。

这就是课本上说的"**面向接口编程，而不是面向实现编程**"。

## 回到 Spring：这行代码和 DI 的关系

现在再看那行代码，你会发现它有个别扭的地方：

```java
private OrderDao orderDao = new OrderDaoImpl();
```

虽然左边用了接口，但**等号右边还是你自己 `new` 的**——也就是说"用哪个实现"这个决定，还是写死在你的代码里，换实现仍然要改这行源码、重新编译。

Spring 的 DI 做的事情，就是**把等号右边这一步也拿走**：

```java
@Autowired
private OrderDao orderDao;   // 注意：没有等号右边了！
```

你只声明"我需要一个 OrderDao"，**Spring 容器在启动时扫描到 `OrderDaoImpl` 上有 `@Repository` 注解，就替你 `new` 好它，再赋值给 `orderDao`**。等价于容器帮你完成了：

```java
orderDao = new OrderDaoImpl();   // 这一行由容器在运行时执行，你代码里看不见
```

想换实现？再写一个实现类打上 `@Repository`（或者用 `@Primary`/`@Qualifier` 指定用哪个），你的 Service 代码**一个字都不用动**。

## 三种写法的演进对比

| 写法 | 谁决定用哪个实现 | 换实现要改代码吗 |
|---|---|---|
| `OrderDao orderDao = new OrderDaoImpl();` | 你，写死在源码里 | 要改这一行 |
| 左边接口 + 配置文件/注解 | 你，但改的是配置不是源码 | 改配置即可 |
| `@Autowired private OrderDao orderDao;` | Spring 容器，运行时决定 | 不改 |

**Spring 容器的全部魔法起点，就是"接管你等号右边的那次 new"**。IoC（控制反转）反转的就是"谁来执行这个 new"的权利。
