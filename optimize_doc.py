# -*- coding: utf-8 -*-
"""
优化《实验室设备预约与借用管理平台-需求分析与详细设计说明书.docx》
在保留原文档全部图片与内容的基础上，补齐模板与样例要求的缺失内容：
  1. 第二章新增 2.7 业务实体分析（原 2.7 非功能性需求 -> 2.8）
  2. 2.8 非功能性需求补充“外部接口需求”
  3. 第三章新增 3.4 核心功能点详细设计（MVC 资源清单 + 类设计）
     （原 3.4 核心算法 -> 3.5，3.5 状态机 -> 3.6，3.6 界面设计 -> 3.7）
  4. 表 3-1 页面清单 -> 表 3-5，交叉引用同步更新
结果另存为“……（优化版）.docx”，原文件不动。
"""
import docx
from docx.shared import Pt
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

SRC = "实验室设备预约与借用管理平台-需求分析与详细设计说明书.docx"
DST = "实验室设备预约与借用管理平台-需求分析与详细设计说明书（优化版）.docx"

doc = docx.Document(SRC)


# ---------- 工具函数 ----------

def find_para(text, exact=True):
    for p in doc.paragraphs:
        if exact and p.text.strip() == text:
            return p
        if not exact and text in p.text:
            return p
    raise ValueError(f"未找到段落: {text}")


def set_para_text(p, text):
    """保留首段 run 的格式，改写段落文本。"""
    runs = p.runs
    if runs:
        runs[0].text = text
        for r in runs[1:]:
            r.text = ""
    else:
        p.add_run(text)


def set_run_cn(run, size=12, east="宋体", latin="Times New Roman"):
    run.font.size = Pt(size)
    run.font.name = latin
    rpr = run._element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.append(rfonts)
    rfonts.set(qn("w:eastAsia"), east)
    rfonts.set(qn("w:ascii"), latin)
    rfonts.set(qn("w:hAnsi"), latin)


def add_para_before(anchor, text, style="Normal", size=12):
    p = anchor.insert_paragraph_before()
    p.style = doc.styles[style]
    run = p.add_run(text)
    if style == "Normal":
        set_run_cn(run, size=size)
    return p


def add_table_before(anchor, header, rows, caption=None, size=10.5):
    """在 anchor 前插入表格（带边框），可选先插表题。"""
    if caption:
        add_para_before(anchor, caption, style="Normal", size=12)
    cols = len(header)
    tbl = doc.add_table(rows=1 + len(rows), cols=cols)
    try:
        tbl.style = doc.styles["Table Grid"]
    except KeyError:
        pass
    # 表头
    for j, h in enumerate(header):
        cell = tbl.rows[0].cells[j]
        cell.text = ""
        run = cell.paragraphs[0].add_run(h)
        run.font.bold = True
        set_run_cn(run, size=size)
    # 数据行
    for i, row in enumerate(rows):
        for j, val in enumerate(row):
            cell = tbl.rows[i + 1].cells[j]
            cell.text = ""
            run = cell.paragraphs[0].add_run(val)
            set_run_cn(run, size=size)
    # 移动到 anchor 之前
    anchor._p.addprevious(tbl._tbl)
    return tbl


# ============================================================
# 一、第二章：新增 2.7 业务实体分析（插到 2.7 非功能性需求之前）
# ============================================================
anchor_nfr = find_para("2.7 非功能性需求")

add_para_before(anchor_nfr, "2.7 业务实体分析", style="Heading 2")
add_para_before(
    anchor_nfr,
    "业务实体（Business Entity）是系统在完成各项业务流程时需要持久化存储的核心业务对象，"
    "是连接需求分析与数据库设计的桥梁。通过对 2.4 节用例描述与 2.5 节核心业务流程的梳理，"
    "本系统共抽象出 10 个业务实体，各实体的标识、含义及主要属性如表 2-10 所示。",
)
add_table_before(
    anchor_nfr,
    ["实体标识", "实体名称", "说明", "主要属性"],
    [
        ["be_user", "用户", "系统登录账号与个人基本信息", "用户名、密码、真实姓名、手机号、角色、状态"],
        ["be_role", "角色", "系统角色（学生/实验室管理员/系统管理员）", "角色名、角色描述"],
        ["be_laboratory", "实验室", "设备所属实验室", "实验室名、位置、负责管理员"],
        ["be_equipment_category", "设备分类", "设备所属分类", "分类名、分类描述"],
        ["be_equipment", "设备", "设备档案与实时状态", "设备编号、名称、分类、实验室、品牌、型号、状态"],
        ["be_reservation", "预约", "用户的设备预约申请与审核状态", "用户、设备、预约日期、起止时间、用途、状态、审核信息"],
        ["be_borrow_record", "借用记录", "设备借出与归还全过程", "关联预约、设备、用户、借出/归还时间、经办人、状态"],
        ["be_maintenance", "维修记录", "设备故障与维修过程", "设备、报修人、故障描述、维修起止、结果、状态"],
        ["be_notification", "通知", "发送给用户的消息通知", "接收用户、标题、内容、是否已读"],
        ["be_operation_log", "操作日志", "关键操作审计日志", "操作用户、操作内容、所属模块、IP、时间"],
    ],
    caption="表 2-10 系统业务实体清单",
)
add_para_before(
    anchor_nfr,
    "上述业务实体之间主要存在如下关联关系：be_role 与 be_user、be_user 与 be_reservation、"
    "be_equipment 与 be_reservation、be_equipment 与 be_borrow_record、be_equipment 与 be_maintenance "
    "均为 1:N 关联，be_reservation 与 be_borrow_record 为 1:1 关联。完整的实体属性与联系通过 E-R 图"
    "（见图 4-1）统一展现，具体字段定义见 4.4 节物理结构设计。",
)
# 原 2.7 非功能性需求 -> 2.8
set_para_text(anchor_nfr, "2.8 非功能性需求")

# 二、2.8 非功能需求：补充外部接口需求（插到“第三章 系统设计”标题之前）
anchor_ch3 = find_para("第三章 系统设计")
add_para_before(
    anchor_ch3,
    "（4）外部接口需求：前后端通过统一 JSON 格式接口通信；系统预留与校园统一身份认证（单点登录）"
    "对接的登录接口；预留短信/邮件通知等第三方服务接口，便于后续扩展。",
)

# ============================================================
# 三、第三章：新增 3.4 核心功能点详细设计（插到 3.4 核心算法设计之前）
# ============================================================
anchor_alg = find_para("3.4 核心算法设计")

add_para_before(anchor_alg, "3.4 核心功能点详细设计（MVC 资源与类设计）", style="Heading 2")
add_para_before(
    anchor_alg,
    "按照课程要求的 MVC 模式，功能点的实现需在表示层、控制层、业务逻辑层与数据访问层分别提供相应资源，"
    "并遵循统一命名规范。本节以系统核心功能点——设备预约、预约审核与设备归还——为例，给出实现各功能点"
    "所需的 MVC 资源清单、具体类设计及对应的序列图。资源统一命名规范为：控制层类以 Controller 结尾、"
    "业务接口以 Service 结尾、业务实现以 ServiceImpl 结尾、数据访问以 Mapper 结尾、实体类直接以业务名词"
    "命名（英文小驼峰）。",
)

# 3.4.1 设备预约
add_para_before(anchor_alg, "3.4.1 设备预约功能点", style="Heading 3")
add_para_before(
    anchor_alg,
    "设备预约是本系统的核心功能点，实现“学生选择设备与时间段提交预约，系统校验设备状态并检测时间冲突，"
    "生成待审核预约记录”的业务逻辑。实现该功能点所需的 MVC 资源如表 3-1 所示。",
)
add_table_before(
    anchor_alg,
    ["层次", "资源名称", "说明"],
    [
        ["表示层 View", "reservation/create.html（预约提交页）、equipment/detail.html（设备详情页）", "接收预约表单、展示设备状态与预约结果"],
        ["控制层 Controller", "ReservationController", "处理预约提交请求、参数校验、调用业务逻辑"],
        ["业务逻辑层 Service", "ReservationService / ReservationServiceImpl", "预约创建与冲突检测核心逻辑"],
        ["数据访问层 DAO", "ReservationMapper、EquipmentMapper", "预约记录读写、设备状态查询"],
        ["实体层 Entity", "Reservation、Equipment、User", "对应预约、设备、用户实体"],
    ],
    caption="表 3-1 设备预约功能点 MVC 资源清单",
)
add_para_before(
    anchor_alg,
    "设备预约功能点的核心类设计如表 3-2 所示，基于上述资源的业务交互过程见 2.5.4 节序列图（图 2-9）。",
)
add_table_before(
    anchor_alg,
    ["类名", "所属层", "主要属性", "主要方法"],
    [
        ["ReservationController", "Controller", "reservationService", "createReservation()、checkConflict()、listMyReservation()、cancelReservation()"],
        ["ReservationService / ReservationServiceImpl", "Service", "reservationMapper、equipmentMapper", "createReservation()、checkConflict()、cancelReservation()"],
        ["ReservationMapper", "DAO", "—", "insert()、selectByEquipmentAndDate()、selectByUserId()、updateStatus()"],
        ["Reservation", "Entity", "id、userId、equipmentId、reserveDate、startTime、endTime、reason、status、auditUserId、auditTime、createTime", "getter/setter"],
    ],
    caption="表 3-2 设备预约功能点核心类设计",
)

# 3.4.2 预约审核
add_para_before(anchor_alg, "3.4.2 预约审核功能点", style="Heading 3")
add_para_before(
    anchor_alg,
    "预约审核实现“管理员查看待审核预约并审核通过/拒绝，系统再次校验时间冲突后更新预约状态”的业务逻辑，"
    "其 MVC 资源与设备预约功能点复用，核心类设计如表 3-3 所示，业务交互序列图见 2.5.4 节图 2-10。",
)
add_table_before(
    anchor_alg,
    ["类名", "所属层", "主要属性", "主要方法"],
    [
        ["ReservationController", "Controller", "reservationService", "listPending()、auditReservation()"],
        ["ReservationServiceImpl", "Service", "reservationMapper、equipmentMapper、operationLogMapper", "auditReservation()、checkConflict()"],
        ["ReservationMapper", "DAO", "—", "selectPending()、updateStatus()、selectById()"],
        ["Reservation", "Entity", "（同表 3-2）", "getter/setter"],
    ],
    caption="表 3-3 预约审核功能点核心类设计",
)

# 3.4.3 设备归还
add_para_before(anchor_alg, "3.4.3 设备归还功能点", style="Heading 3")
add_para_before(
    anchor_alg,
    "设备归还实现“管理员检查归还设备，正常则设备恢复可用，损坏则创建维修记录并置为维修中”的业务逻辑，"
    "其核心类设计如表 3-4 所示，业务交互序列图见 2.5.4 节图 2-11。",
)
add_table_before(
    anchor_alg,
    ["类名", "所属层", "主要属性", "主要方法"],
    [
        ["BorrowController", "Controller", "borrowService", "returnEquipment()、listBorrowRecords()"],
        ["BorrowServiceImpl", "Service", "borrowMapper、equipmentMapper、maintenanceMapper", "returnEquipment()、createMaintenanceIfDamaged()"],
        ["BorrowMapper", "DAO", "—", "selectByUserId()、updateReturnInfo()"],
        ["MaintenanceMapper", "DAO", "—", "insert()"],
        ["BorrowRecord", "Entity", "id、reservationId、equipmentId、userId、borrowTime、expectedReturnTime、actualReturnTime、status", "getter/setter"],
    ],
    caption="表 3-4 设备归还功能点核心类设计",
)

# 章节重编号
set_para_text(anchor_alg, "3.5 核心算法设计")
set_para_text(find_para("3.5 设备状态机设计"), "3.6 设备状态机设计")
set_para_text(find_para("3.6 界面设计（UI 原型）"), "3.7 界面设计（UI 原型）")

# 表 3-1 页面清单 -> 表 3-5（图题 + 引用）
set_para_text(find_para("表 3-1 系统主要页面清单"), "表 3-5 系统主要页面清单")

# 交叉引用更新
for p in doc.paragraphs:
    if "如表 3-1 所示" in p.text:
        set_para_text(p, p.text.replace("如表 3-1 所示", "如表 3-5 所示"))
    if "见 3.5 节" in p.text:
        set_para_text(p, p.text.replace("见 3.5 节", "见 3.6 节"))

doc.save(DST)
print("已保存:", DST)
