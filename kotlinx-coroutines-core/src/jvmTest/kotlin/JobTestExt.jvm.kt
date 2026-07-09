package kotlinx.coroutines


actual fun kotlinx.coroutines.Job.printJobHierarchy(indent: String, isLast: Boolean) {
    // 1. 确定当前节点的连线前缀
    val prefix = when {
        indent.isEmpty() -> "Root: "
        isLast -> "└── "
        else -> "├── "
    }

    // 2. 构造 Job 的描述信息 (类名 + 哈希值 + 状态)
    val jobClassName = this::class.java.simpleName.ifEmpty { "Job" }
    val status = when {
        isActive -> "Active"
        isCancelled -> "Cancelled"
        isCompleted -> "Completed"
        else -> "New"
    }
    println("$indent$prefix$jobClassName@${Integer.toHexString(hashCode())} [$status]")

    // 3. 计算下一层级的缩进前缀
    val nextIndent = indent + if (indent.isEmpty()) {
        "      " // Root 后的缩进
    } else {
        if (isLast) "    " else "│   "
    }

    // 4. 递归处理所有子 Job
    val childrenList = children.toList()
    childrenList.forEachIndexed { index, child ->
        child.printJobHierarchy(nextIndent, index == childrenList.size - 1)
    }
}
