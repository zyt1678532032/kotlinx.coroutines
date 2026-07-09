package kotlinx.coroutines


/**
 * 打印 Job 及其所有子 Job 的层次结构
 *
 * ```
 * 输出示例
 * Root: TestJobImpl@5f2050f6 [Active]
 *       ├── StandaloneCoroutine@3d8c7aca [Active]
 *       │   ├── StandaloneCoroutine@5cb9f427 [Active]
 *       │   └── StandaloneCoroutine@74455847 [Active]
 *       └── StandaloneCoroutine@6d31130d [Active]
 * ```
 * @param indent 当前缩进字符串（内部调用使用）
 * @param isLast 是否是当前层级的最后一个节点（用于确定连线形状）
 */
expect fun Job.printJobHierarchy(indent: String = "", isLast: Boolean = true)
