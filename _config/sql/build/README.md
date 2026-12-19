# Open 支付平台 SQL 验证

在 dax-pay-open 仓根运行以下命令。使用 Node.js 22 或以上版本，无需 Java 编译产物或数据库连接配置。

```powershell
node --test _config/sql/build/check-entity-schema.test.mjs _config/sql/build/verify-install.test.mjs
node _config/sql/build/check-entity-schema.mjs
node _config/sql/build/verify-artifacts.mjs
node _config/sql/build/verify-install.mjs
```

每一步都应检查退出码。静态或敏感数据校验失败时先修复源头并重新导出，禁止手工修改三份 SQL。

## 验证范围

- `check-entity-schema.mjs [table.sql路径]` 默认使用同仓 `_config/sql/table.sql`。扫描主源码、继承字段、Mapper 隐式实体、主键、字段类型、处理器声明和注释，核对关键业务部分唯一索引的列与条件。通道商户号要求有效行非空白，资金交易仅约束普通和网关两种形态，转账容器按通道隔离。状态列默认 varchar(32)，两张易支付协议表保留 integer。四级行政区划保留编码主键。带时区时间对应 OffsetDateTime，未指定精度的 PostgreSQL 时间戳按默认微秒精度处理。
- 解析器面向项目导出器的 pg_dump 格式及当前 Java 写法，不执行注解处理器、类型转换器或 Mapper 查询。调整实体注解、命名策略和导出格式时应同步添加测试。若新增索引承担关键唯一性，在 uniqueKeys 中登记具体范围。静态检查只核对已登记的条件，不证明并发行为。
- `verify-artifacts.mjs` 保留原有敏感数据检查，针对同仓纯净和演示数据文件。它不接收暂存目录。
- `verify-install.mjs [SQL目录]` 默认读取同仓 `_config/sql` 的三份 SQL。Windows 使用 WSL 内的 Docker，Linux 使用本机 Docker，需预先准备本地镜像 postgres:16。只运行可信的安装产物。容器不拉取镜像、不接外网、不发布端口、不挂宿主目录，结束时停止并自动移除。
- 安装命令先建仅含 table.sql 的基准库，再分别在空库中以单事务执行 table.sql 与 data.sql 或 data-demo.sql。检查两套菜单存在、纯净库无交易、演示库有交易，并核对 public 的表、列、约束、索引和注释。只输出结构差异对象名或失败位置，不打印数据。校验范围不含视图、函数及逐行种子内容。
- CLI 的基准来自待验 DDL，不能单独识别开发库尚未导出的改动。需要和开发库快照核对时，由已有导出流程执行模块导出的 `catalogSql`，将返回行的 `jsonb_object_agg` 传给 `verifyInstall(expected, tableSql, pureSql, demoSql)`，其余三个参数为 SQL 文件正文。验证模块自身不读取开发库连接信息。

## 导出时验证

导出默认检查实体、字段、注释和关键部分唯一索引。任一检查失败均在替换 SQL 产物前终止。需要同时验证两套装机数据时，执行 `node _config/sql/build/export-sql.mjs --verify-install`。该选项使用 all 模式，将两个隔离空库和导出源库的 public 结构直接比较。试跑时可用 `--out-dir` 指向工作区根下的临时目录。
