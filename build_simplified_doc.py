# -*- coding: utf-8 -*-
"""
生成《实验室设备预约与借用管理平台-需求分析与详细设计说明书（简化版）.docx》
- 按参考教材《J2EE课程设计指导》第2章 2.1~2.4 的结构重组
- 压缩所有啰嗦文字至参考教材的简洁程度
- 保留教师要求的用例图 / 活动图 / 序列图 / MVC 类设计 / 状态机
- 补齐 3 个缺失小节：软硬件环境需求、开发环境配置、数据库安全性设计
- 图片从“优化版”docx 提取后重新插入
"""
import os
import zipfile
from io import BytesIO

import docx
from docx import Document
from docx.shared import Pt, Cm, Inches, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

SRC = "实验室设备预约与借用管理平台-需求分析与详细设计说明书（优化版）.docx"
DST = "实验室设备预约与借用管理平台-需求分析与详细设计说明书（简化版）.docx"
MEDIA_DIR = ".pdfimg/media"

# 图片名 -> 图题 映射（按 imageN.png 顺序）
FIG_MAP = {
    "image1.png":  "图 2-1 系统角色图（Business Actor）",
    "image2.png":  "图 2-2 系统总体用例图",
    "image3.png":  "图 2-3 学生用户功能用例图",
    "image4.png":  "图 2-4 实验室管理员功能用例图",
    "image5.png":  "图 2-5 系统管理员功能用例图",
    "image6.png":  "图 2-6 学生预约设备活动图",
    "image7.png":  "图 2-7 管理员审核预约活动图",
    "image8.png":  "图 2-8 设备归还活动图",
    "image9.png":  "图 2-9 序列图：学生预约设备",
    "image10.png": "图 2-10 序列图：管理员审核预约",
    "image11.png": "图 2-11 序列图：设备归还",
    "image12.png": "图 3-1 MVC 三层架构图",
    "image13.png": "图 3-2 系统功能结构图",
    "image14.png": "图 3-3 设备状态机图",
    "image15.png": "图 4-2 PC 端首页（设备列表）原型",
    "image16.png": "图 4-3 移动端首页（设备列表）原型",
    "image17.png": "图 4-1 系统数据库 E-R 图",
}

# 图片显示宽度（英寸），按宽高比设定
FIG_WIDTH = {
    "image1.png": 5.0, "image2.png": 5.0, "image3.png": 4.5, "image4.png": 4.5,
    "image5.png": 4.5, "image6.png": 3.5, "image7.png": 4.0, "image8.png": 3.8,
    "image9.png": 5.0, "image10.png": 5.0, "image11.png": 5.0, "image12.png": 4.0,
    "image13.png": 5.5, "image14.png": 5.5, "image15.png": 5.5, "image16.png": 3.0,
    "image17.png": 6.0,
}


def extract_media():
    os.makedirs(MEDIA_DIR, exist_ok=True)
    z = zipfile.ZipFile(SRC)
    for name in FIG_MAP:
        data = z.read("word/media/" + name)
        with open(os.path.join(MEDIA_DIR, name), "wb") as f:
            f.write(data)


# ---------- 文档工具 ----------
def set_font(run, ea="宋体", ascii_font="Times New Roman", size=12, bold=False):
    run.font.name = ascii_font
    run.font.size = Pt(size)
    run.font.bold = bold
    rPr = run._element.get_or_add_rPr()
    rFonts = rPr.find(qn("w:rFonts"))
    if rFonts is None:
        rFonts = OxmlElement("w:rFonts")
        rPr.append(rFonts)
    rFonts.set(qn("w:eastAsia"), ea)
    rFonts.set(qn("w:ascii"), ascii_font)
    rFonts.set(qn("w:hAnsi"), ascii_font)


def H(doc, level, text):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(10 if level == 1 else 6)
    p.paragraph_format.space_after = Pt(6 if level == 1 else 3)
    sizes = {1: 16, 2: 14, 3: 12}
    r = p.add_run(text)
    set_font(r, ea="黑体", ascii_font="黑体", size=sizes[level], bold=True)
    if level == 1:
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    return p


def P(doc, text, indent=True, align=None):
    p = doc.add_paragraph()
    if indent:
        p.paragraph_format.first_line_indent = Pt(24)
    p.paragraph_format.line_spacing = 1.4
    if align:
        p.alignment = align
    r = p.add_run(text)
    set_font(r)
    return p


def CAP(doc, text):
    """图题/表题（居中，加粗）"""
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(3)
    p.paragraph_format.space_after = Pt(6)
    r = p.add_run(text)
    set_font(r, ea="黑体", ascii_font="黑体", size=10.5, bold=True)
    return p


def FIG(doc, img_name, caption):
    path = os.path.join(MEDIA_DIR, img_name)
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run()
    r.add_picture(path, width=Inches(FIG_WIDTH[img_name]))
    CAP(doc, caption)


def TBL(doc, caption, header, rows, widths=None):
    """表题在上，表格在下"""
    CAP(doc, caption)
    t = doc.add_table(rows=1, cols=len(header))
    t.style = "Table Grid"
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    hdr = t.rows[0].cells
    for i, h in enumerate(header):
        hdr[i].text = ""
        r = hdr[i].paragraphs[0].add_run(h)
        set_font(r, ea="黑体", ascii_font="黑体", size=10.5, bold=True)
        hdr[i].paragraphs[0].alignment = WD_ALIGN_PARAGRAPH.CENTER
    for row in rows:
        cells = t.add_row().cells
        for i, val in enumerate(row):
            cells[i].text = ""
            r = cells[i].paragraphs[0].add_run(val)
            set_font(r, size=10.5)
    if widths:
        for i, w in enumerate(widths):
            for row in t.rows:
                row.cells[i].width = Inches(w)
    return t


def build():
    extract_media()
    doc = Document()

    # 页面设置 A4
    sec = doc.sections[0]
    sec.page_width = Cm(21.0)
    sec.page_height = Cm(29.7)
    sec.left_margin = Cm(2.5)
    sec.right_margin = Cm(2.5)
    sec.top_margin = Cm(2.5)
    sec.bottom_margin = Cm(2.5)

    # Normal 样式
    st = doc.styles["Normal"]
    st.font.name = "Times New Roman"
    st.font.size = Pt(12)
    st.element.rPr.rFonts.set(qn("w:eastAsia"), "宋体")

    # ---------- 封面 ----------
    for _ in range(3):
        doc.add_paragraph()
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("南京理工大学"); set_font(r, ea="黑体", ascii_font="黑体", size=22, bold=True)
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("软件课程设计 I"); set_font(r, ea="黑体", ascii_font="黑体", size=18, bold=True)
    doc.add_paragraph()
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("实验室设备预约与借用管理平台"); set_font(r, ea="黑体", ascii_font="黑体", size=20, bold=True)
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("Laboratory Equipment Reservation and Borrowing"); set_font(r, ascii_font="Times New Roman", size=12)
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("Management Platform (LEBMS)"); set_font(r, ascii_font="Times New Roman", size=12)
    doc.add_paragraph()
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("需求分析与详细设计说明书"); set_font(r, ea="黑体", ascii_font="黑体", size=16, bold=True)
    for _ in range(4):
        doc.add_paragraph()
    for line in ["组　　号：________", "组　　长：________（学号 + 姓名）",
                 "成　　员：________（学号 + 姓名）", "成　　员：________（学号 + 姓名）"]:
        p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        r = p.add_run(line); set_font(r, size=14)
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("指导教师：徐　建"); set_font(r, size=14)
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run("日　　期：2026 年 8 月"); set_font(r, size=14)
    doc.add_page_break()

    # ---------- 目录 ----------
    H(doc, 1, "目　　录")
    toc = [
        "第一章 项目概述",
        "第二章 需求分析",
        "第三章 系统设计",
        "第四章 详细设计",
        "第五章 系统结构",
        "第六章 团队分工与开发计划",
        "附录 A 数据库建表脚本（MySQL）",
    ]
    for t in toc:
        p = doc.add_paragraph()
        r = p.add_run(t); set_font(r, size=12)
        p.paragraph_format.space_after = Pt(6)
    doc.add_page_break()

    # ================= 第一章 项目概述 =================
    H(doc, 1, "第一章 项目概述")
    H(doc, 2, "1.1 项目背景与意义")
    P(doc, "高校实验室设备种类繁多、信息分散，预约靠线下登记，借用与归还记录不完整、设备状态难以实时跟踪。本项目开发基于 Web 的“实验室设备预约与借用管理平台（LEBMS）”，对设备信息统一管理，实现“预约—审核—借出—归还—维修”的闭环管理。")
    H(doc, 2, "1.2 项目名称与定位")
    P(doc, "项目名称：实验室设备预约与借用管理平台（英文名 LEBMS）。项目定位：面向高校实验室的学生、教师及管理员，以 Web 应用提供设备查询、预约、借还与维修管理等功能，支持 PC 浏览器与移动终端访问。")
    H(doc, 2, "1.3 项目目标")
    for t in [
        "统一管理实验室设备信息，提供设备查询与在线预约；",
        "自动检测预约时间冲突，避免重复预约；",
        "提供预约审核、借出、归还、维修的全流程管理；",
        "记录设备借用与维修历史，跟踪设备生命周期状态；",
        "采用 MVC 多层架构，支持 PC 与移动端访问。",
    ]:
        P(doc, "· " + t, indent=False)
    H(doc, 2, "1.4 系统角色概述")
    P(doc, "系统共定义三类角色，如表 1-1 所示。")
    TBL(doc, "表 1-1 系统角色说明",
        ["角色名称", "角色说明"],
        [["学生用户", "设备查询与预约者，可注册登录、查询设备、预约/取消预约、查看个人记录。"],
         ["实验室管理员", "设备日常管理者，负责设备与分类维护、预约审核、借出/归还、维修及统计。"],
         ["系统管理员", "系统基础数据管理者，负责用户、实验室、角色权限与操作日志。"]])

    # ================= 第二章 需求分析 =================
    H(doc, 1, "第二章 需求分析")
    P(doc, "本章回答系统“做什么”，明确功能边界与用户需求。")
    H(doc, 2, "2.1 系统角色识别")
    P(doc, "系统识别出学生用户、实验室管理员与系统管理员三类角色，如图 2-1 所示。")
    FIG(doc, "image1.png", FIG_MAP["image1.png"])
    H(doc, 2, "2.2 系统总体功能需求")
    P(doc, "各角色对平台的需求如表 2-1 所示，总体用例图如图 2-2 所示。")
    TBL(doc, "表 2-1 系统总体功能需求",
        ["角色", "需求描述"],
        [["学生用户", "注册登录；按分类/关键词/状态查询设备；预约/取消预约；查看预约与借用历史。"],
         ["实验室管理员", "设备与分类维护；预约审核；办理借出/归还；维修管理；数据统计。"],
         ["系统管理员", "用户、实验室、角色权限管理；操作日志查询。"]])
    FIG(doc, "image2.png", FIG_MAP["image2.png"])
    H(doc, 2, "2.3 功能性需求分析")
    H(doc, 3, "2.3.1 学生用户功能需求")
    P(doc, "学生用户通过系统完成注册登录、设备查询、预约/取消预约、查看个人记录等，其用例图如图 2-3 所示。")
    FIG(doc, "image3.png", FIG_MAP["image3.png"])
    H(doc, 3, "2.3.2 实验室管理员功能需求")
    P(doc, "实验室管理员负责设备管理、预约审核、借出/归还、维修与统计，其用例图如图 2-4 所示。")
    FIG(doc, "image4.png", FIG_MAP["image4.png"])
    H(doc, 3, "2.3.3 系统管理员功能需求")
    P(doc, "系统管理员负责用户、实验室、角色权限与日志管理，其用例图如图 2-5 所示。")
    FIG(doc, "image5.png", FIG_MAP["image5.png"])
    H(doc, 2, "2.4 用例概述")
    P(doc, "系统核心用例如表 2-2 所示。")
    TBL(doc, "表 2-2 系统核心用例",
        ["用例编号", "用例名称", "参与者", "功能概述"],
        [["BU01", "用户登录", "学生/管理员", "校验用户名密码，按角色进入系统。"],
         ["BU02", "用户注册", "学生", "注册账号，默认角色为学生。"],
         ["BU03", "设备查询", "学生", "按分类/关键词/状态查询设备。"],
         ["BU04", "预约设备", "学生", "选择设备与时间段预约，自动检测冲突。"],
         ["BU05", "取消预约", "学生", "取消本人未借出的预约。"],
         ["BU06", "预约审核", "实验室管理员", "审核预约（通过/拒绝）。"],
         ["BU07", "办理借出", "实验室管理员", "借出设备，生成借用记录。"],
         ["BU08", "办理归还", "实验室管理员", "归还设备，正常/损坏分支处理。"]])
    H(doc, 2, "2.5 核心业务流程")
    H(doc, 3, "2.5.1 学生预约设备流程")
    P(doc, "学生选择设备与时间段提交预约，系统检测时间冲突后生成待审核记录，如图 2-6 所示。")
    FIG(doc, "image6.png", FIG_MAP["image6.png"])
    H(doc, 3, "2.5.2 管理员审核预约流程")
    P(doc, "管理员查看待审核预约并给出审核结论，如图 2-7 所示。")
    FIG(doc, "image7.png", FIG_MAP["image7.png"])
    H(doc, 3, "2.5.3 设备归还流程")
    P(doc, "管理员检查设备状态，正常则恢复可用，损坏则转入维修，如图 2-8 所示。")
    FIG(doc, "image8.png", FIG_MAP["image8.png"])
    H(doc, 3, "2.5.4 关键交互序列图")
    P(doc, "预约、审核、归还三条交互的序列图如图 2-9、图 2-10、图 2-11 所示。")
    FIG(doc, "image9.png", FIG_MAP["image9.png"])
    FIG(doc, "image10.png", FIG_MAP["image10.png"])
    FIG(doc, "image11.png", FIG_MAP["image11.png"])
    H(doc, 2, "2.6 核心业务规则")
    H(doc, 3, "2.6.1 预约时间冲突规则")
    P(doc, "同一设备同一时段不允许存在两个有效预约。设已有预约 A_start～A_end，新预约 B_start～B_end，当 B_start < A_end 且 B_end > A_start 时判定冲突。")
    H(doc, 3, "2.6.2 设备状态流转规则")
    P(doc, "设备状态在“可用—已预约—借用中—维修中”间流转：审核通过置“已预约”，借出置“借用中”，归还正常恢复“可用”，损坏置“维修中”，维修完成恢复“可用”。")
    H(doc, 2, "2.7 业务实体")
    P(doc, "系统抽象出 10 个业务实体：用户、角色、实验室、设备分类、设备、预约、借用记录、维修记录、通知、操作日志，对应 be_user、be_role、be_laboratory、be_equipment_category、be_equipment、be_reservation、be_borrow_record、be_maintenance、be_notification、be_operation_log，其关系见 4.2 节 E-R 图。")
    H(doc, 2, "2.8 非功能性需求")
    P(doc, "（1）性能：页面响应不超过 2 秒，支持 50 个并发用户，设备列表分页加载。", indent=False)
    P(doc, "（2）安全：密码加盐哈希存储，登录后方可预约，管理员接口需权限校验。", indent=False)
    P(doc, "（3）可维护性：Controller 不直接操作数据库，Service 承载业务，Mapper 负责数据访问。", indent=False)
    P(doc, "（4）外部接口：前后端统一 JSON 接口，预留单点登录与短信/邮件接口。", indent=False)
    H(doc, 2, "2.9 软硬件环境需求")
    P(doc, "系统采用浏览器/服务器（B/S）模式，基于 J2EE 技术开发，具体软硬件环境如下：")
    for t in [
        "（1）硬件环境：普通 PC 或云服务器；",
        "（2）操作系统：Windows / Linux；",
        "（3）数据库系统：MySQL 5.7 及以上；",
        "（4）Web 服务器：Tomcat 9 及以上；",
        "（5）Java 运行环境：JDK 8 及以上；",
        "（6）客户端：PC 浏览器与移动终端浏览器。",
    ]:
        P(doc, t, indent=False)

    # ================= 第三章 系统设计 =================
    H(doc, 1, "第三章 系统设计")
    P(doc, "本章回答系统“怎么做”，描述总体结构、模块划分与开发环境。")
    H(doc, 2, "3.1 系统概述")
    P(doc, "系统围绕项目、设备、预约、借还三大核心对象组织，实现设备全流程管理。")
    H(doc, 2, "3.2 软件架构设计")
    P(doc, "系统采用 MVC 多层架构：表示层负责展示，控制层负责分发与校验，业务逻辑层承载核心业务，数据访问层负责数据库操作，架构如图 3-1 所示。")
    FIG(doc, "image12.png", FIG_MAP["image12.png"])
    H(doc, 2, "3.3 系统总体结构")
    P(doc, "系统按用户端、管理端与系统管理三大子系统组织，总体功能结构如图 3-2 所示。")
    FIG(doc, "image13.png", FIG_MAP["image13.png"])
    H(doc, 2, "3.4 子系统的结构与功能")
    P(doc, "各主要模块的职责、主要功能与关键类如表 3-1 所示。")
    TBL(doc, "表 3-1 主要模块一览",
        ["模块", "主要功能", "关键类"],
        [["用户认证与权限", "注册、登录、退出与基于角色的访问控制", "AuthController、UserService、UserMapper"],
         ["设备管理", "设备与分类增删改查、状态维护、查询分页", "EquipmentController、EquipmentService"],
         ["预约管理", "预约创建、冲突检测、取消、审核", "ReservationController、ReservationService"],
         ["借还管理", "办理借出、归还，借用记录查询", "BorrowController、BorrowService"],
         ["维修管理", "维修记录创建、跟踪与完成恢复", "MaintenanceController、MaintenanceService"],
         ["数据统计", "设备/预约/借还统计与仪表盘", "AdminController、StatisticsService"],
         ["系统管理", "用户、实验室、角色权限与日志管理", "SysUserController、LaboratoryController"]])
    H(doc, 2, "3.5 开发环境的配置")
    P(doc, "后端采用 Maven 构建，开发工具推荐 IntelliJ IDEA（或 Eclipse）；前端使用 Vue + Element Plus（Node.js 环境）；数据库工具使用 Navicat/DataGrip。开发时需保证 JDK、MySQL、Tomcat 版本一致，前后端按统一接口规范联调。")
    H(doc, 2, "3.6 核心功能点详细设计（MVC 资源与类设计）")
    P(doc, "按课程要求的 MVC 模式，功能点需在表示层、控制层、业务逻辑层与数据访问层分别提供资源，并遵循统一命名规范（Controller / Service / ServiceImpl / Mapper / 实体小驼峰）。本节以设备预约、预约审核、设备归还三个核心功能点为例。")
    H(doc, 3, "3.6.1 设备预约功能点")
    P(doc, "设备预约实现“学生提交预约，系统校验设备状态并检测时间冲突，生成待审核记录”，其 MVC 资源如表 3-2 所示，核心类设计如表 3-3 所示，交互序列图见图 2-9。")
    TBL(doc, "表 3-2 设备预约功能点 MVC 资源清单",
        ["层次", "资源名称", "说明"],
        [["表示层", "reservation/create.html、equipment/detail.html", "预约提交页、设备详情页"],
         ["控制层", "ReservationController", "处理预约请求、参数校验"],
         ["业务逻辑层", "ReservationService / ReservationServiceImpl", "预约创建与冲突检测"],
         ["数据访问层", "ReservationMapper、EquipmentMapper", "预约读写、设备状态查询"],
         ["实体层", "Reservation、Equipment、User", "预约、设备、用户实体"]])
    TBL(doc, "表 3-3 设备预约功能点核心类设计",
        ["类名", "所属层", "主要属性", "主要方法"],
        [["ReservationController", "Controller", "reservationService", "createReservation()、cancelReservation()"],
         ["ReservationServiceImpl", "Service", "reservationMapper、equipmentMapper", "createReservation()、checkConflict()"],
         ["ReservationMapper", "DAO", "—", "insert()、selectByEquipmentAndDate()"],
         ["Reservation", "Entity", "id、userId、equipmentId、reserveDate、startTime、endTime、status", "getter/setter"]])
    H(doc, 3, "3.6.2 预约审核功能点")
    P(doc, "预约审核实现“管理员审核通过/拒绝，系统再次校验冲突后更新预约状态”，核心类设计如表 3-4 所示，交互序列图见图 2-10。")
    TBL(doc, "表 3-4 预约审核功能点核心类设计",
        ["类名", "所属层", "主要属性", "主要方法"],
        [["ReservationController", "Controller", "reservationService", "listPending()、auditReservation()"],
         ["ReservationServiceImpl", "Service", "reservationMapper、operationLogMapper", "auditReservation()、checkConflict()"],
         ["ReservationMapper", "DAO", "—", "selectPending()、updateStatus()"]])
    H(doc, 3, "3.6.3 设备归还功能点")
    P(doc, "设备归还实现“检查归还设备，正常恢复可用，损坏则创建维修记录”，核心类设计如表 3-5 所示，交互序列图见图 2-11。")
    TBL(doc, "表 3-5 设备归还功能点核心类设计",
        ["类名", "所属层", "主要属性", "主要方法"],
        [["BorrowController", "Controller", "borrowService", "returnEquipment()、listBorrowRecords()"],
         ["BorrowServiceImpl", "Service", "borrowMapper、equipmentMapper、maintenanceMapper", "returnEquipment()、createMaintenanceIfDamaged()"],
         ["BorrowMapper", "DAO", "—", "selectByUserId()、updateReturnInfo()"],
         ["MaintenanceMapper", "DAO", "—", "insert()"]])
    H(doc, 2, "3.7 核心算法设计")
    P(doc, "核心算法为“预约时间冲突检测”，在提交预约与审核时调用，通过比对同一设备当天有效预约与新预约时间段是否重叠判断冲突。伪代码如下：")
    P(doc, "输入：equipmentId（设备）、date（日期）、newStart、newEnd（新时间段）；输出：isConflict。", indent=False)
    P(doc, "1. 查询该设备当天状态为 PENDING/APPROVED 的有效预约；", indent=False)
    P(doc, "2. 若存在 existing 满足 newStart < existing.end_time 且 newEnd > existing.start_time，则返回冲突；", indent=False)
    P(doc, "3. 否则返回无冲突。", indent=False)
    H(doc, 2, "3.8 设备状态机设计")
    P(doc, "设备状态机描述设备从“可用”经“已预约”“借用中”“维修中”回到“可用”的完整生命周期，如图 3-3 所示。")
    FIG(doc, "image14.png", FIG_MAP["image14.png"])

    # ================= 第四章 详细设计 =================
    H(doc, 1, "第四章 详细设计")
    P(doc, "本章给出数据库详细设计与界面原型设计。")
    H(doc, 2, "4.1 数据库选型")
    P(doc, "系统采用 MySQL 作为数据库管理系统，字符集采用 utf8mb4 以支持中文。")
    H(doc, 2, "4.2 概念结构设计（E-R 图）")
    P(doc, "系统共抽象出 10 个实体，各实体间 E-R 关系如图 4-1 所示。")
    FIG(doc, "image17.png", FIG_MAP["image17.png"])
    H(doc, 2, "4.3 逻辑结构设计")
    P(doc, "主要关系与基数：角色—用户 1:N；用户—预约/借用记录 1:N；设备—预约/借用记录/维修记录 1:N；设备分类—设备 1:N；实验室—设备 1:N；预约—借用记录 1:1。")
    H(doc, 2, "4.4 物理结构设计（表结构）")
    P(doc, "系统共 10 张表，各表结构如下。")
    H(doc, 3, "4.4.1 role（角色表）")
    TBL(doc, "表 4-1 role 表结构", ["字段名", "数据类型", "约束", "说明"],
        [["id", "BIGINT", "PK，自增", "角色 ID"], ["role_name", "VARCHAR(50)", "NOT NULL，UNIQUE", "角色名称"],
         ["description", "VARCHAR(200)", "", "角色描述"]])
    H(doc, 3, "4.4.2 user（用户表）")
    TBL(doc, "表 4-2 user 表结构", ["字段名", "数据类型", "约束", "说明"],
        [["id", "BIGINT", "PK，自增", "用户 ID"], ["username", "VARCHAR(50)", "NOT NULL，UNIQUE", "用户名"],
         ["password", "VARCHAR(100)", "NOT NULL", "密码（加盐哈希）"], ["real_name", "VARCHAR(50)", "", "真实姓名"],
         ["phone", "VARCHAR(20)", "", "手机号"], ["role_id", "BIGINT", "FK→role.id", "所属角色"],
         ["status", "TINYINT", "DEFAULT 1", "状态"], ["create_time", "DATETIME", "DEFAULT CURRENT_TIMESTAMP", "创建时间"]])
    H(doc, 3, "4.4.3 laboratory（实验室表）")
    TBL(doc, "表 4-3 laboratory 表结构", ["字段名", "数据类型", "约束", "说明"],
        [["id", "BIGINT", "PK，自增", "实验室 ID"], ["lab_name", "VARCHAR(100)", "NOT NULL", "实验室名称"],
         ["location", "VARCHAR(200)", "", "位置"], ["manager_id", "BIGINT", "FK→user.id", "负责管理员"],
         ["status", "TINYINT", "DEFAULT 1", "状态"], ["create_time", "DATETIME", "DEFAULT CURRENT_TIMESTAMP", "创建时间"]])
    H(doc, 3, "4.4.4 equipment_category（设备分类表）")
    TBL(doc, "表 4-4 equipment_category 表结构", ["字段名", "数据类型", "约束", "说明"],
        [["id", "BIGINT", "PK，自增", "分类 ID"], ["category_name", "VARCHAR(50)", "NOT NULL", "分类名称"],
         ["description", "VARCHAR(200)", "", "分类描述"], ["create_time", "DATETIME", "DEFAULT CURRENT_TIMESTAMP", "创建时间"]])
    H(doc, 3, "4.4.5 equipment（设备表）")
    TBL(doc, "表 4-5 equipment 表结构", ["字段名", "数据类型", "约束", "说明"],
        [["id", "BIGINT", "PK，自增", "设备 ID"], ["equipment_no", "VARCHAR(50)", "NOT NULL，UNIQUE", "设备编号"],
         ["equipment_name", "VARCHAR(100)", "NOT NULL", "设备名称"], ["category_id", "BIGINT", "FK→equipment_category.id", "所属分类"],
         ["laboratory_id", "BIGINT", "FK→laboratory.id", "所属实验室"], ["brand", "VARCHAR(50)", "", "品牌"],
         ["model", "VARCHAR(50)", "", "型号"], ["description", "VARCHAR(500)", "", "描述"],
         ["status", "VARCHAR(20)", "DEFAULT AVAILABLE", "状态"], ["image_url", "VARCHAR(200)", "", "图片"],
         ["create_time", "DATETIME", "DEFAULT CURRENT_TIMESTAMP", "创建时间"]])
    H(doc, 3, "4.4.6 reservation（预约表）")
    TBL(doc, "表 4-6 reservation 表结构", ["字段名", "数据类型", "约束", "说明"],
        [["id", "BIGINT", "PK，自增", "预约 ID"], ["user_id", "BIGINT", "FK→user.id", "预约用户"],
         ["equipment_id", "BIGINT", "FK→equipment.id", "预约设备"], ["reserve_date", "DATE", "NOT NULL", "预约日期"],
         ["start_time", "TIME", "NOT NULL", "开始时间"], ["end_time", "TIME", "NOT NULL", "结束时间"],
         ["reason", "VARCHAR(200)", "", "用途说明"], ["status", "VARCHAR(20)", "DEFAULT PENDING", "状态"],
         ["audit_user_id", "BIGINT", "", "审核人"], ["audit_time", "DATETIME", "", "审核时间"],
         ["reject_reason", "VARCHAR(200)", "", "拒绝原因"], ["create_time", "DATETIME", "DEFAULT CURRENT_TIMESTAMP", "创建时间"]])
    H(doc, 3, "4.4.7 borrow_record（借用记录表）")
    TBL(doc, "表 4-7 borrow_record 表结构", ["字段名", "数据类型", "约束", "说明"],
        [["id", "BIGINT", "PK，自增", "借用记录 ID"], ["reservation_id", "BIGINT", "FK→reservation.id", "关联预约"],
         ["equipment_id", "BIGINT", "FK→equipment.id", "设备"], ["user_id", "BIGINT", "FK→user.id", "借用用户"],
         ["borrow_time", "DATETIME", "", "借出时间"], ["expected_return_time", "DATETIME", "", "预计归还时间"],
         ["actual_return_time", "DATETIME", "", "实际归还时间"], ["borrow_operator", "BIGINT", "", "借出经办人"],
         ["return_operator", "BIGINT", "", "归还经办人"], ["status", "VARCHAR(20)", "DEFAULT BORROWED", "状态"],
         ["remark", "VARCHAR(200)", "", "备注"], ["create_time", "DATETIME", "DEFAULT CURRENT_TIMESTAMP", "创建时间"]])
    H(doc, 3, "4.4.8 maintenance（维修记录表）")
    TBL(doc, "表 4-8 maintenance 表结构", ["字段名", "数据类型", "约束", "说明"],
        [["id", "BIGINT", "PK，自增", "维修记录 ID"], ["equipment_id", "BIGINT", "FK→equipment.id", "设备"],
         ["report_user_id", "BIGINT", "FK→user.id", "报修人"], ["fault_description", "VARCHAR(500)", "", "故障描述"],
         ["maintenance_reason", "VARCHAR(500)", "", "维修原因"], ["start_time", "DATETIME", "", "维修开始"],
         ["end_time", "DATETIME", "", "维修结束"], ["maintenance_result", "VARCHAR(500)", "", "维修结果"],
         ["status", "VARCHAR(20)", "DEFAULT PENDING", "状态"], ["remark", "VARCHAR(200)", "", "备注"]])
    H(doc, 3, "4.4.9 notification（通知表）")
    TBL(doc, "表 4-9 notification 表结构", ["字段名", "数据类型", "约束", "说明"],
        [["id", "BIGINT", "PK，自增", "通知 ID"], ["user_id", "BIGINT", "FK→user.id", "接收用户"],
         ["title", "VARCHAR(100)", "", "标题"], ["content", "VARCHAR(500)", "", "内容"],
         ["is_read", "TINYINT", "DEFAULT 0", "是否已读"], ["create_time", "DATETIME", "DEFAULT CURRENT_TIMESTAMP", "创建时间"]])
    H(doc, 3, "4.4.10 operation_log（操作日志表）")
    TBL(doc, "表 4-10 operation_log 表结构", ["字段名", "数据类型", "约束", "说明"],
        [["id", "BIGINT", "PK，自增", "日志 ID"], ["user_id", "BIGINT", "FK→user.id", "操作用户"],
         ["operation", "VARCHAR(100)", "", "操作内容"], ["module", "VARCHAR(50)", "", "所属模块"],
         ["ip", "VARCHAR(50)", "", "操作 IP"], ["create_time", "DATETIME", "DEFAULT CURRENT_TIMESTAMP", "操作时间"]])
    H(doc, 2, "4.5 数据库安全性设计")
    P(doc, "数据库采用 MySQL 默认账户管理，密码加密（加盐哈希）存储；应用通过基于角色的访问控制（RBAC）限制各角色对数据的操作权限，管理员接口均需权限校验。各角色对主要数据表的权限如表 4-11 所示。")
    TBL(doc, "表 4-11 权限控制",
        ["数据表", "学生用户", "实验室管理员", "系统管理员"],
        [["role", "—", "—", "增删改查"], ["user", "改（本人）", "查", "增删改查"],
         ["laboratory", "—", "查", "增删改查"], ["equipment_category", "—", "增删改查", "—"],
         ["equipment", "查", "增删改查", "查"], ["reservation", "增/删/查（本人）", "查/改（审核）", "查"],
         ["borrow_record", "查（本人）", "增/改/查", "查"], ["maintenance", "—", "增/改/查", "查"],
         ["notification", "查（本人）", "—", "—"], ["operation_log", "—", "—", "查"]])
    H(doc, 2, "4.6 界面原型设计")
    P(doc, "界面原型设计在实质性开发前进行，用于确认需求、梳理业务。系统按 PC 端与移动端分别设计，PC 端首页如图 4-2 所示，移动端首页如图 4-3 所示。")
    FIG(doc, "image15.png", FIG_MAP["image15.png"])
    FIG(doc, "image16.png", FIG_MAP["image16.png"])
    P(doc, "系统主要页面清单如表 4-12 所示。")
    TBL(doc, "表 4-12 系统主要页面清单", ["所属端", "页面路径", "页面功能"],
        [["用户端", "/login、/register", "登录、注册"], ["用户端", "/equipment", "设备列表（分类/关键词/状态筛选）"],
         ["用户端", "/equipment/:id", "设备详情与预约入口"], ["用户端", "/reservation", "我的预约"],
         ["用户端", "/borrow", "我的借用"], ["用户端", "/profile", "个人中心"],
         ["管理端", "/admin/dashboard", "数据统计"], ["管理端", "/admin/equipment", "设备管理"],
         ["管理端", "/admin/reservation", "预约审核"], ["管理端", "/admin/borrow", "借用管理"],
         ["管理端", "/admin/maintenance", "维修管理"], ["系统管理", "/admin/user", "用户管理"]])

    # ================= 第五章 系统结构 =================
    H(doc, 1, "第五章 系统结构")
    H(doc, 2, "5.1 后端项目结构")
    P(doc, "后端采用分层包结构组织代码，目录如下：", indent=False)
    for line in [
        "src/main/java/com/example/lab",
        "├── controller    # AuthController、EquipmentController、ReservationController、BorrowController、MaintenanceController、AdminController",
        "├── service      # UserService、EquipmentService、ReservationService、BorrowService",
        "├── service/impl # 各 Service 实现类",
        "├── mapper       # UserMapper、EquipmentMapper、ReservationMapper、BorrowMapper",
        "└── entity       # User、Equipment、Reservation、BorrowRecord",
    ]:
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.2
        r = p.add_run(line); set_font(r, ascii_font="Consolas", size=10.5)
    H(doc, 2, "5.2 前端页面结构")
    P(doc, "前端页面按用户端与管理端组织，PC 端与移动端共用响应式页面。", indent=False)
    for line in [
        "├── login / register   # 登录 / 注册",
        "├── index              # 首页",
        "├── equipment          # 设备列表 / 详情",
        "├── reservation        # 我的预约",
        "├── borrow             # 我的借用",
        "├── profile            # 个人中心",
        "└── admin              # dashboard / equipment / reservation / borrow / maintenance / user",
    ]:
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.2
        r = p.add_run(line); set_font(r, ascii_font="Consolas", size=10.5)
    H(doc, 2, "5.3 前后端接口规范")
    P(doc, "前后端通过统一 JSON 接口通信，返回结构 {code, message, data}；采用 RESTful 风格路由，写操作由后端进行权限与合法性校验。")

    # ================= 第六章 团队分工与开发计划 =================
    H(doc, 1, "第六章 团队分工与开发计划")
    H(doc, 2, "6.1 团队分工")
    P(doc, "两人分工如表 6-1 所示。")
    TBL(doc, "表 6-1 团队分工表", ["成员", "负责内容", "代码重点"],
        [["成员 A", "用户端 + 核心预约业务（注册登录、设备查询、预约与冲突检测、我的预约/借用）", "AuthController、EquipmentController、ReservationController、UserService、ReservationService"],
         ["成员 B", "管理端 + 借还管理（设备管理、预约审核、借出/归还、维修、统计）", "AdminController、BorrowController、MaintenanceController、BorrowService、MaintenanceService"]])
    P(doc, "数据库设计、MVC 架构、接口规范、测试与文档由两人共同完成。")
    H(doc, 2, "6.2 开发计划")
    TBL(doc, "表 6-2 开发计划表", ["时间段", "主要任务"],
        [["8.26～8.29", "需求分析、用例图、ER 图、数据库设计、系统架构、页面原型、详细设计书"],
         ["8.30～9.2", "项目搭建、数据库建表、登录注册、用户权限、前端基础框架"],
         ["9.3～9.6", "设备管理、设备查询、预约冲突检测"],
         ["9.7～9.9", "预约审核、借出、归还、维修"],
         ["9.10～9.12", "移动端适配、测试、Bug 修复、UI 优化"],
         ["9.13", "完整功能测试、SQL 整理、项目打包"],
         ["9.14～9.20", "总报告、个人小结、演示视频、答辩准备"]])

    # ================= 附录 =================
    H(doc, 1, "附录 A 数据库建表脚本（MySQL）")
    P(doc, "以下为系统数据库建表脚本（SQL DDL），供编码阶段使用。", indent=False)
    sql = """CREATE DATABASE IF NOT EXISTS lebms DEFAULT CHARSET utf8mb4;
USE lebms;
CREATE TABLE role (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role_name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
  description VARCHAR(200) COMMENT '角色描述'
) ENGINE=InnoDB COMMENT='角色表';
CREATE TABLE user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  password VARCHAR(100) NOT NULL COMMENT '密码(加盐哈希)',
  real_name VARCHAR(50) COMMENT '真实姓名',
  phone VARCHAR(20) COMMENT '手机号',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_user_role FOREIGN KEY (role_id) REFERENCES role(id)
) ENGINE=InnoDB COMMENT='用户表';
CREATE TABLE laboratory (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  lab_name VARCHAR(100) NOT NULL COMMENT '实验室名称',
  location VARCHAR(200) COMMENT '位置',
  manager_id BIGINT COMMENT '负责管理员',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_lab_manager FOREIGN KEY (manager_id) REFERENCES user(id)
) ENGINE=InnoDB COMMENT='实验室表';
CREATE TABLE equipment_category (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
  description VARCHAR(200) COMMENT '分类描述',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='设备分类表';
CREATE TABLE equipment (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  equipment_no VARCHAR(50) NOT NULL UNIQUE COMMENT '设备编号',
  equipment_name VARCHAR(100) NOT NULL COMMENT '设备名称',
  category_id BIGINT NOT NULL COMMENT '分类ID',
  laboratory_id BIGINT NOT NULL COMMENT '实验室ID',
  brand VARCHAR(50) COMMENT '品牌',
  model VARCHAR(50) COMMENT '型号',
  description VARCHAR(500) COMMENT '描述',
  status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态',
  image_url VARCHAR(200) COMMENT '图片',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME COMMENT '更新时间',
  CONSTRAINT fk_equip_cat FOREIGN KEY (category_id) REFERENCES equipment_category(id),
  CONSTRAINT fk_equip_lab FOREIGN KEY (laboratory_id) REFERENCES laboratory(id)
) ENGINE=InnoDB COMMENT='设备表';
CREATE TABLE reservation (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '预约用户',
  equipment_id BIGINT NOT NULL COMMENT '预约设备',
  reserve_date DATE NOT NULL COMMENT '预约日期',
  start_time TIME NOT NULL COMMENT '开始时间',
  end_time TIME NOT NULL COMMENT '结束时间',
  reason VARCHAR(200) COMMENT '用途说明',
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态',
  audit_user_id BIGINT COMMENT '审核人',
  audit_time DATETIME COMMENT '审核时间',
  reject_reason VARCHAR(200) COMMENT '拒绝原因',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_resv_user FOREIGN KEY (user_id) REFERENCES user(id),
  CONSTRAINT fk_resv_equip FOREIGN KEY (equipment_id) REFERENCES equipment(id),
  INDEX idx_resv_equip_date (equipment_id, reserve_date)
) ENGINE=InnoDB COMMENT='预约表';
CREATE TABLE borrow_record (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  reservation_id BIGINT COMMENT '关联预约',
  equipment_id BIGINT NOT NULL COMMENT '设备',
  user_id BIGINT NOT NULL COMMENT '借用用户',
  borrow_time DATETIME COMMENT '借出时间',
  expected_return_time DATETIME COMMENT '预计归还时间',
  actual_return_time DATETIME COMMENT '实际归还时间',
  borrow_operator BIGINT COMMENT '借出经办人',
  return_operator BIGINT COMMENT '归还经办人',
  status VARCHAR(20) NOT NULL DEFAULT 'BORROWED' COMMENT '状态',
  remark VARCHAR(200) COMMENT '备注',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_br_resv FOREIGN KEY (reservation_id) REFERENCES reservation(id),
  CONSTRAINT fk_br_equip FOREIGN KEY (equipment_id) REFERENCES equipment(id),
  CONSTRAINT fk_br_user FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB COMMENT='借用记录表';
CREATE TABLE maintenance (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  equipment_id BIGINT NOT NULL COMMENT '设备',
  report_user_id BIGINT COMMENT '报修人',
  fault_description VARCHAR(500) COMMENT '故障描述',
  maintenance_reason VARCHAR(500) COMMENT '维修原因',
  start_time DATETIME COMMENT '维修开始',
  end_time DATETIME COMMENT '维修结束',
  maintenance_result VARCHAR(500) COMMENT '维修结果',
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态',
  remark VARCHAR(200) COMMENT '备注',
  CONSTRAINT fk_mt_equip FOREIGN KEY (equipment_id) REFERENCES equipment(id),
  CONSTRAINT fk_mt_user FOREIGN KEY (report_user_id) REFERENCES user(id)
) ENGINE=InnoDB COMMENT='维修记录表';
CREATE TABLE notification (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '接收用户',
  title VARCHAR(100) COMMENT '标题',
  content VARCHAR(500) COMMENT '内容',
  is_read TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_noti_user FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB COMMENT='通知表';
CREATE TABLE operation_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT COMMENT '操作用户',
  operation VARCHAR(100) COMMENT '操作内容',
  module VARCHAR(50) COMMENT '所属模块',
  ip VARCHAR(50) COMMENT '操作IP',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_log_user FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB COMMENT='操作日志表';"""
    for line in sql.split("\n"):
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.0
        p.paragraph_format.space_after = Pt(0)
        r = p.add_run(line if line else " ")
        set_font(r, ascii_font="Consolas", size=9)

    doc.save(DST)
    print("saved:", DST)


if __name__ == "__main__":
    build()
