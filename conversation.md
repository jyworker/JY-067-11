# 实现汉字相似度 LRU 缓存

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-11

---

**User**

实现一个「汉字相似度缓存层」，基于 LRU 策略缓存最近查询的汉字对相似度结果。要求支持缓存容量配置、命中率统计、过期策略（按时间或按访问频率），并提供  CacheStats  接口查询命中率、未命中数、驱逐数。

**Assistant**

我来先了解一下项目结构，然后实现汉字相似度缓存层。

让我查看项目的核心代码，了解汉字相似度计算的现有实现。


让我读取核心文件了解项目的设计模式和API结构。

让我查看一下工具类中是否有可复用的 LRU 实现或其他缓存工具。



现在我对项目结构有了清晰的了解。这是一个 Java 汉字相似度计算项目。让我创建任务计划并实现汉字相似度缓存层。



现在开始实现。首先创建缓存统计接口和实现类。

让我开始创建缓存相关的类。首先创建 CacheStats 接口。




现在创建缓存配置类和过期策略枚举。





现在创建 CacheStats 的实现类。





现在实现 LRU 缓存核心类。首先创建缓存条目类，然后实现 LRU 缓存。






现在创建 LRU 缓存核心实现类。








现在创建带缓存的 IHanziSimilar 装饰器实现。考虑到汉字相似度的对称性（similar(a,b) == similar(b,a)），我们会对 key 进行标准化以提高缓存命中率。






让我查看一下 HanziSimilars 类，以便在工厂类中添加缓存相似度的创建方法。






现在更新任务状态，并在 HanziSimilars 工厂类中添加缓存方法，然后在 HanziSimilarBs 中集成缓存支持。





现在在 HanziSimilars 工厂类中添加缓存方法。







现在在 HanziSimilarBs 中添加缓存支持。让我先读取完整的文件，然后进行修改。









现在在 HanziSimilarBs 类中添加缓存配置和相关方法。










现在添加缓存相关的配置方法，并修改 init 和 similar 方法来支持缓存。











现在修改 init 方法和 similar 方法来支持缓存。让我先查看当前文件的 init 方法和 similar 方法的位置。









现在修改 init 和 similar 方法，并添加缓存统计方法。












让我先查看现有的测试类，了解项目的测试风格。









现在创建缓存功能的单元测试。










现在创建 CachedHanziSimilar 和在 HanziSimilarBs 中集成的测试。











现在让我们运行测试来验证缓存层的实现是否正确。











编译成功。现在运行测试来验证缓存功能。













测试代码有类型错误，char 需要转换为 String。让我修复测试文件。











现在修复 timeExpireIntegrationTest 方法中的同样问题。













现在再次运行测试。











LruSimilarCacheTest 的 10 个测试全部通过。有 2 个测试因为 context 为 null 而失败。让我修复这两个测试，使用 HanziSimilarBs 来正确初始化上下文。













cachedHanziSimilar 字段是私有的，我需要用反射来获取。让我修复测试。














现在修复 timeExpireIntegrationTest 测试方法。















现在再次运行测试。


















所有 17 个测试全部通过！让我们运行完整的测试套件，确保没有破坏现有功能。


















所有 25 个测试全部通过！让我更新任务状态并做最终总结。


## 汉字相似度缓存层实现完成

我已经成功实现了基于 LRU 策略的汉字相似度缓存层。以下是实现的完整内容：

### 新增文件

#### API 层
- [CacheStats.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-11/src/main/java/com/github/houbb/nlp/hanzi/similar/api/CacheStats.java) - 缓存统计接口，提供命中率、未命中数、驱逐数等查询

#### 缓存核心层（support/cache）
- [ExpirePolicy.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-11/src/main/java/com/github/houbb/nlp/hanzi/similar/support/cache/ExpirePolicy.java) - 过期策略枚举（NONE/TIME/ACCESS_FREQUENCY）
- [CacheConfig.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-11/src/main/java/com/github/houbb/nlp/hanzi/similar/support/cache/CacheConfig.java) - 缓存配置类，支持容量、过期时间、最大访问次数等配置
- [DefaultCacheStats.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-11/src/main/java/com/github/houbb/nlp/hanzi/similar/support/cache/DefaultCacheStats.java) - CacheStats 默认实现，使用原子计数器
- [CacheEntry.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-11/src/main/java/com/github/houbb/nlp/hanzi/similar/support/cache/CacheEntry.java) - 缓存条目，记录值、创建时间、最后访问时间、访问次数
- [LruSimilarCache.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-11/src/main/java/com/github/houbb/nlp/hanzi/similar/support/cache/LruSimilarCache.java) - LRU 缓存核心实现，基于 LinkedHashMap，支持线程安全

#### 相似度装饰器
- [CachedHanziSimilar.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-11/src/main/java/com/github/houbb/nlp/hanzi/similar/support/similar/CachedHanziSimilar.java) - 带缓存的 IHanziSimilar 装饰器，实现了汉字对 key 的标准化（利用对称性提高缓存命中率）

#### 测试文件
- [LruSimilarCacheTest.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-11/src/test/java/com/github/houbb/nlp/hanzi/similar/support/cache/LruSimilarCacheTest.java) - LRU 缓存单元测试（10 个测试用例）
- [CachedHanziSimilarTest.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-11/src/test/java/com/github/houbb/nlp/hanzi/similar/support/similar/CachedHanziSimilarTest.java) - 缓存集成测试（7 个测试用例）

### 修改文件

- [HanziSimilars.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-11/src/main/java/com/github/houbb/nlp/hanzi/similar/support/similar/HanziSimilars.java) - 新增 `cached()` 工厂方法
- [HanziSimilarBs.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067/JY-067-11/src/main/java/com/github/houbb/nlp/hanzi/similar/bs/HanziSimilarBs.java) - 集成缓存支持，提供 `cacheEnabled()`、`cacheConfig()`、`cacheCapacity()`、`cacheStats()` 等方法

### 核心特性

1. **LRU 淘汰策略** - 基于 LinkedHashMap 实现，超出容量时自动淘汰最近最少使用的条目
2. **容量配置** - 通过 `CacheConfig.capacity()` 配置最大缓存条目数（默认 1024）
3. **多种过期策略**：
   - `NONE` - 不过期（仅 LRU 淘汰）
   - `TIME` - 按时间过期（基于最后访问时间）
   - `ACCESS_FREQUENCY` - 按访问频率过期（达到最大访问次数后过期）
4. **命中率统计** - `CacheStats` 接口提供 `hitCount()`、`missCount()`、`evictionCount()`、`hitRate()`、`requestCount()` 等统计
5. **对称 key 优化** - 利用 `similar(a,b) == similar(b,a)` 的特性，对 key 进行标准化，提高缓存命中率
6. **线程安全** - 使用 `ReentrantLock` 保证并发安全

### 使用示例

```java
// 方式一：通过 HanziSimilarBs 启用缓存
HanziSimilarBs bs = HanziSimilarBs.newInstance()
        .cacheEnabled(true)
        .cacheCapacity(1024)
        .init();

double result = bs.similar('汉', '字');
CacheStats stats = bs.cacheStats();
System.out.println("命中率: " + stats.hitRate());

// 方式二：带过期策略的缓存
CacheConfig config = CacheConfig.newInstance()
        .capacity(500)
        .expirePolicy(ExpirePolicy.TIME)
        .expireTimeMillis(60000); // 60秒过期

HanziSimilarBs bs2 = HanziSimilarBs.newInstance()
        .cacheEnabled(true)
        .cacheConfig(config)
        .init();

// 方式三：直接使用 CachedHanziSimilar 装饰器
IHanziSimilar delegate = new HanziSimilar();
CachedHanziSimilar cached = HanziSimilars.cached(delegate, 100);
```

所有 **25 个测试全部通过**（原有 8 个 + 新增 17 个），功能完整可用。

---

