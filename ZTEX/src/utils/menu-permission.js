const BASE64_CHARS = '23456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz~#%&*+-'

const LEGACY_MENU_PERMISSION_MAP = {
  BjdLrMnu: '7%4kPeEtPFpw2%.'
}

const LEGACY_MENU_PERMISSION_REVERSE_MAP = Object.fromEntries(
  Object.entries(LEGACY_MENU_PERMISSION_MAP).map(([key, value]) => [value, key])
)

const DECODE_MAP = [
  128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
  128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
  128, 128, 128, 58, 128, 59, 60, 128, 128, 128, 61, 62, 128, 63, 128, 128,
  128, 128, 0, 1, 2, 3, 4, 5, 6, 7, 128, 128, 128, 128, 128, 128,
  128, 8, 9, 10, 11, 12, 13, 14, 15, 128, 16, 17, 18, 19, 20, 128,
  21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 128, 128, 128, 128, 128,
  128, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 128, 43, 44, 45,
  46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 128, 128, 128, 57, 128,
  128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
  128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
  128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
  128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
  128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
  128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
  128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128,
  128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128, 128
]

export const MENU_PERMISSION_GROUPS = [
  {
    key: 'BjGlMnu',
    label: '报价管理',
    children: [
      { key: 'KHTrackMnu', label: '客户资料管理' },
      { key: 'Nkhkfgz', label: '客户开发跟踪记录表' },
      { key: 'MnyGYSin', label: '供应商调查表' },
      { key: 'MnuXPREC', label: '询盘记录登记' },
      { key: 'BjdLrMnu', label: '报价单录入' },
      { key: 'MnuHJDMx', label: '核价单明细' },
      { key: 'mnuNewHJD', label: '新核价单' },
      { key: 'GCXjdMnu', label: '供应商报价表' },
      { key: 'MycgBj_Mnu', label: '贸易采购报价' }
    ]
  },
  {
    key: 'HtGlMnu',
    label: '合同管理',
    children: [
      { key: 'mnuDDreview', label: '订单评审表' },
      { key: 'MnuDDHSQ', label: '订单号申请' },
      { key: 'N60', label: '补单申请表' },
      { key: 'mnuSync', label: '订单数据同步' },
      { key: 'mnuPriceSQ', label: '价格审批申请表' },
      { key: 'WxhtLrMnu', label: '外销合同录入' },
      { key: 'N54', label: '销售合同' },
      { key: 'MnuFhJH', label: '发货计划' },
      { key: 'AMZ1', label: '亚马逊订单跟踪' },
      { key: 'mnuAMBSL', label: '阿米巴算料表' },
      { key: 'CGJGHTMnu', label: '面料采购合同' },
      { key: 'G1', label: '面料采购合同' },
      { key: 'cgtclMnu', label: '填充料采购合同' },
      { key: 'J1', label: '成品加工合同' },
      { key: 'K1', label: '贸易采购合同' },
      { key: 'DfsqMnu', label: '电放申请表' },
      { key: 'cgsqMnu', label: '采购申请表' },
      { key: 'bcpjyMnu', label: '半成品检验报告' }
    ]
  },
  {
    key: 'ProdMngMnu',
    label: '生产管理',
    children: [
      { key: 'MLJHMnu', label: '面料计划表' },
      { key: 'FLJHMnu', label: '辅料计划表' },
      { key: 'mnuMLJDB', label: '面料进度表' },
      { key: 'OrderTransferMnu', label: '订单生产传递单' },
      { key: 'mnuclbg', label: '生产车间-产量报工' },
      { key: 'mnuscTask', label: '订单排产-生产任务' },
      { key: 'mnuSCSMLog', label: '扫码日报表查询' },
      { key: 'MnuJCwkrjh', label: '车间工作日计划' },
      { key: 'mnuSCSMRK', label: '生产<入库>扫码' },
      { key: 'mnuSMEdt', label: '生产工序扫码' },
      { key: 'KMN17', label: '柬埔寨面料跟踪表' },
      { key: 'mnuFJCHD', label: '发柬埔寨出货单' },
      { key: 'mnucjkl', label: '裁剪开料单' },
      { key: 'cltjbMnu', label: '产量统计表' },
      { key: 'MnuScddGZD', label: '生产订单跟踪单' },
      { key: 'cjsjtjbMnu', label: '车间数据统计表' },
      { key: 'W1', label: '半成品外发加工单' },
      { key: 'DzddMnu', label: '定制订单' },
      { key: 'N1', label: '验货报告' },
      { key: 'MnuSCCLBG', label: '生产产量报工' },
      { key: 'mnuBlSQB', label: '备料申请表' },
      { key: 'gzdMnu', label: '车间员工工资表' },
      { key: 'N50', label: '行政人员工资表' }
    ]
  },
  {
    key: 'mnuPMC1',
    label: 'PMC管理',
    children: [
      { key: 'mnuPMCchjh', label: 'PMC出货计划表' },
      { key: 'mnuPMCscjh', label: 'PMC月生产计划表' },
      { key: 'mnuPMCZscjh', label: 'PMC周生产计划表' },
      { key: 'mnuPMCcjzjh', label: 'PMC裁剪周生产计划' },
      { key: 'mnuPMFRjzjh', label: 'PMC缝纫周生产计划' },
      { key: 'mnuPMCKKzjh', label: 'PMC拷扣周生产计划' },
      { key: 'mnuPMCBZzjh', label: 'PMC包装周生产计划' },
      { key: 'PMCmlyjh', label: 'PMC面料月计划' },
      { key: 'PMCmlgxWkJH', label: 'PMC面料工序周计划' },
      { key: 'PmcFLyjh', label: 'PMC辅料月计划' },
      { key: 'PMCFlZjh', label: 'PMC辅料周计划' }
    ]
  },
  {
    key: 'R1',
    label: '出入库管理',
    children: [
      { key: 'R2', label: '原料入库单' },
      { key: 'O1', label: '原料出库单' },
      { key: 'MnuMLCRK', label: '面料出入库登记' },
      { key: 'kccxnew', label: '库存查询' },
      { key: 'DscpKcMnu', label: '电商成品库存' },
      { key: 'BCPinMnu', label: '半成品入库单' },
      { key: 'BCPoutMnu', label: '半成品出库单' },
      { key: 'cpwf75', label: '成品外发加工台帐' },
      { key: 'MnuRckSM', label: '成品入出库扫码' },
      { key: 'CPRkdMnu', label: '成品入库单' },
      { key: 'CPCkdMnu', label: '成品出库单' },
      { key: 'mnuKCkwCX', label: '成品库存库位查询' },
      { key: 'mnuYWchd', label: '业务出货单管理' },
      { key: 'mnuNxKC', label: '内销库存查询' },
      { key: 'H1RkHxHzb', label: '生产入库汇总表' },
      { key: 'tmKccxMnu', label: '条码库存实时查询' },
      { key: 'Mnukgchtzd', label: '客供出货通知单' },
      { key: 'mnuTmKCB', label: '条码库存表' },
      { key: 'MnuN46', label: '面料领料单' },
      { key: 'MnuN47', label: '辅料领料单' },
      { key: 'N46', label: '网购领料单' },
      { key: 'N32', label: '入/出库单查询编辑' }
    ]
  },
  {
    key: 'DzGlMnu',
    label: '单证管理',
    children: [
      { key: 'NewDzMnu', label: '新建单证' },
      { key: 'OpenDzMnu', label: '打开单证' },
      { key: 'DzLockMnu', label: '单证锁定' },
      { key: 'DyDzMnu', label: '打印单证' },
      { key: 'bgtsCeMnu', label: '退税表' },
      { key: 'tsQRDJMnu', label: '退税确认登记' },
      { key: 'YpKjMnu', label: '样品快件' },
      { key: 'DfddMnu', label: '网络代发订单' },
      { key: 'DhtzMnu', label: '窗帘大货贴纸' },
      { key: 'csynMnu', label: '长沙浴帘' },
      { key: 'sxjfmnu', label: '水星家纺代发明细' },
      { key: 'N1688DF', label: '1688代发明细' },
      { key: 'JhddMnu', label: '拣货订单商品明细' },
      { key: 'MnuYPKF', label: '样品开发单' },
      { key: 'YpJxLrMnu', label: '样品收寄录入' },
      { key: 'YpJxCxMnu', label: '样品收寄查询' },
      { key: 'N30', label: '样品收寄签审' }
    ]
  },
  {
    key: 'N4',
    label: '帐务管理',
    children: [
      { key: 'SkMnu', label: '结汇记录' },
      { key: 'OthYFRecMnu', label: '其他应付记录' },
      { key: 'FKSQDMnu', label: '付款申请单' },
      { key: 'N19', label: '开票记录' },
      { key: 'FPOutMnu', label: '发票记录' },
      { key: 'YsZkCxMnu', label: '应收帐款-国外' },
      { key: 'yszkgnMnu', label: '内销应收-国内' },
      { key: 'N39', label: '应付帐款查询' },
      { key: 'YfQcmnu', label: '应付帐款余额初始化' },
      { key: 'DDCBMnu', label: '订单成本查询' },
      { key: 'mnuCBHSB', label: '成本核算表' },
      { key: 'DDYFMngMnu', label: '订单费用管理' },
      { key: 'tpgj1', label: '财务出纳管理' },
      { key: 'FkMnu', label: '付款记录' },
      { key: 'SKRecMnu', label: '收款记录' },
      { key: 'CashFlowMnu', label: '现金流水账' },
      { key: 'BankFlowMnu', label: '银行流水账' },
      { key: 'YhzHzbMnu', label: '出纳报告单' }
    ]
  },
  {
    key: 'XtCxMnu',
    label: '系统查询',
    children: [
      { key: 'ZjlCxMnu', label: '总经理查询' },
      { key: 'BmJlCxMnu', label: '部门经理查询' },
      { key: 'YwyCxMnu', label: '业务员查询' },
      { key: 'gzltjMnu', label: '工作量统计' },
      { key: 'DxZxMnu', label: '订单数量执查询（D）' }
    ]
  },
  {
    key: 'N15',
    label: '基础资料管理',
    children: [
      { key: 'MnuMaterialLib', label: '物料编码库' },
      { key: 'SpkGlMnu', label: '商品库管理' },
      { key: 'CphxmxMnu', label: '产品花型库' },
      { key: 'NetPrtMnu', label: '网购产品库' },
      { key: 'GwKhMnu', label: '客户管理' },
      { key: 'GnKhMnu', label: '供应商管理' },
      { key: 'HdzlMnu', label: '货代管理' },
      { key: 'DmkGlMnu', label: '基础代码库管理' },
      { key: 'EmpMnu', label: '员工信息管理' }
    ]
  },
  {
    key: 'SysMnu',
    label: '系统管理',
    children: [
      { key: 'GxttMnu', label: '公司抬头编辑' },
      { key: 'YhyQxMnu', label: '用户与权限管理' },
      { key: 'U1', label: 'U盾管理' },
      { key: 'DailyMnu', label: '系统操作日志' },
      { key: 'DataRtMnu', label: '分配数据使用人员' },
      { key: 'changeDatemnu', label: '维护系统日期' },
      { key: 'HtzfMnu', label: '合同作废管理' }
    ]
  },
  {
    key: 'HlpMnu',
    label: '帮助',
    children: [
      { key: 'LoadNewMnu', label: '上传新版本' },
      { key: 'UpdRptMnu', label: '更新最新报表' },
      { key: 'RegMnu', label: '系统注册' }
    ]
  },
  {
    key: 'QtQx',
    label: '其他权限',
    children: [
      { key: 'AllowWxDj', label: '允许编辑查看外销单价' },
      { key: 'AllowSgDj', label: '允许编辑查看采购单价' },
      { key: 'AllowMLJHDj', label: '允许查看面料计划含税单价' },
      { key: 'AllowFLJHDj', label: '允许查看辅料计划含税单价' },
      { key: 'AllowDelCate', label: '允许删除产品类别' },
      { key: 'AllowSetCateFld', label: '允许设置产品类别显示字段' },
      { key: 'AllowCBYC', label: '允许查看成本利润预测' },
      { key: 'AllowEdtCBHSB', label: '允许编辑《成本核算表》' },
      { key: 'AllowLKBXJLSP', label: '有付款申请[经理]审批权限' },
      { key: 'AllowLKBXZJLSP', label: '有付款申请[总经理]审批权限' },
      { key: 'AllowLKBXCWSP', label: '有付款申请[财务]审批权限' },
      { key: 'AllowYSBJLSP', label: '有预算表经理审批权限' },
      { key: 'AllowYSBZJLSP', label: '有预算表总经理审批权限' },
      { key: 'AllowFKJLSP', label: '有付款经理审批权限' },
      { key: 'AllowFKZJLSP', label: '有付款总经理审批权限' },
      { key: 'AllowSKZJLSP', label: '有收款总经理审批权限' },
      { key: 'AllowKPTZJLSP', label: '有开票通知经理审批权限' },
      { key: 'AllowKPTZZJLSP', label: '有开票通知总经理审批权限' },
      { key: 'AllowDDZXEND', label: '允许设置订单<执行完毕>状态' },
      { key: 'AllowDDFacOK', label: '允许设置订单<工厂完成>状态' },
      { key: 'AllowRKDKC', label: '允许录入库存类单据' },
      { key: 'AllowRCKDDJJE', label: '允许查看出入库单价金额' },
      { key: 'AllowViewDelClient', label: '允许查看和恢复已删除客户资料' },
      { key: 'AllowScctdPushToPlan', label: '允许从生产传递单下推计划' },
      { key: 'AllowJZKC', label: '允许结转库存' },
      { key: 'AllowSetHJDitem', label: '允许定义核价单计算栏' },
      { key: 'AllowAddDedInoutData', label: '允许补充定额单进出仓数据' },
      { key: 'AllowHjd2Config', label: '允许配置核价单2内容' },
      { key: 'AllowSCCTDZGData', label: '允许在生产传递单输入装柜数据' },
      { key: 'AllowEdtDDHPlanDate', label: '允许修改月度生产计划数据' },
      { key: 'AllowEdtWeekPlan', label: '允许修改周生产计划' },
      { key: 'AllowEdtCLTJB', label: '允许修改产量统计表' },
      { key: 'AllowDeleteRKD', label: '开通删除入库单权限' },
      { key: 'AllowInitCtdSatet', label: '允许设置传递单至新建状态' },
      { key: 'AllowSHCPCLRK', label: '允许审核成品超量入库' },
      { key: 'AllowSHYCLCLRK', label: '允许审核原材料超量入库' },
      { key: 'AllowSetZERODay', label: '允许设置库存初始清零日期' },
      { key: 'AllowPRBooking', label: '允许对付款申请单进行记账操作' },
      { key: 'AllowYYWSPWXHT', label: '允许引用未审批的外销合同' },
      { key: 'AllowScRkHxAll', label: '允许根据条码重新核销成品生产入库的数据' },
      { key: 'AllowChnageDB', label: '允许切换至其他历史数据库' },
      { key: 'AllowEdtDdhMLQK', label: '允许修改订单号表面料情况' },
      { key: 'AllowEdtDdhFLQK', label: '允许修改订单号表辅料情况' },
      { key: 'AllowEdtDdhSCQK', label: '允许修改订单号表生产情况' },
      { key: 'AllowPlanFactory', label: '允许生产排产' },
      { key: 'AllowEdtPrtQty', label: '允许填报产量' },
      { key: 'AllowSeePrtPrice', label: '允许查看工价' },
      { key: 'AllowEditPrtPrice', label: '允许编辑工价' },
      { key: 'AllowMLJYRec', label: '允许填报裁剪车间面料检验记录' },
      { key: 'AllowCJBBCaiJian', label: '允许填制裁剪车间报表' },
      { key: 'AllowCJBBFengZhi', label: '允许填制缝制车间报表' },
      { key: 'AllowCJBBHoudao', label: '允许填制后道包装报表' },
      { key: 'AllowCJBBCkch', label: '允许填制仓库出货报表' },
      { key: 'AllowEdtCJGXData', label: '允许维护车间工序表' },
      { key: 'AllowEdtCJManData', label: '允许维护车间员工表' },
      { key: 'AllowSetMLJD', label: '允许设置传递单的面料进度' },
      { key: 'AllowSetFLJD', label: '允许设置传递单的辅料进度' },
      { key: 'AllowSetDCJD', label: '允许设置订仓进度' },
      { key: 'ShowKhRiskInfo', label: '显示客户欠款风险的相关提醒' },
      { key: 'AllowEditJHSKU', label: '允许修改订仓计划的SKU' },
      { key: 'AllowEditMGSL', label: '允许修改生产排产的每包数量' },
      { key: 'AllowunLockSCPrn', label: '允许解锁生产排产的打印锁定' },
      { key: 'AllowAdjustPrdQty', label: '允许调整生产传递单生产数量' },
      { key: 'AllowSetCtdCJSatet', label: '允许设置裁剪完成状态' },
      { key: 'AllowEdtPMCchjh', label: '允许修改PMC出货计划' },
      { key: 'AllowEdtPMCMonSCJH', label: '允许修改PMC月生产计划' },
      { key: 'AllowEdtPMCWeekSCJH', label: '允许修改PMC周生产计划' },
      { key: 'AllowEdtPMCCjWeekSCJH', label: '允许修改PMC裁剪周生产计划' },
      { key: 'AllowEdtPMCFrWeekSCJH', label: '允许修改PMC缝纫周生产计划' },
      { key: 'AllowEdtPMCKkWeekSCJH', label: '允许修改PMC拷扣周生产计划' },
      { key: 'AllowEdtPMCBzWeekSCJH', label: '允许修改PMC包装周生产计划' },
      { key: 'AllowEdtCJCCData', label: '只读时允许修改裁剪员工修改裁剪尺寸' },
      { key: 'AllowOprCtdFx', label: '允许生产传递单分箱操作' },
      { key: 'AllowDelHasScanSCM', label: '允许删除已扫码的生产码' },
      { key: 'AllowEditXPPD', label: '允许编辑绣片排单的数据' },
      { key: 'AllowEditXPWC', label: '允许编辑绣片完成的数据' },
      { key: 'AllowEditXPSCRK', label: '允许编辑绣片生产入库的数据' },
      { key: 'AllowEditXPSCCK', label: '允许编辑绣片生产出库的数据' },
      { key: 'AllowEditXPRK', label: '允许编辑绣片入库的数据' },
      { key: 'AllowEditXPCK', label: '允许编辑绣片出库的数据' },
      { key: 'AllowEditCJPD', label: '允许编辑裁剪排单的数据' },
      { key: 'AllowEditCJWC', label: '允许编辑裁剪完成的数据' },
      { key: 'AllowEditFRPD', label: '允许编辑缝纫排单的数据' },
      { key: 'AllowEditFRWC', label: '允许编辑缝纫完成的数据' },
      { key: 'AllowEditFCPD', label: '允许编辑防尘袋排单的数据' },
      { key: 'AllowEditFCWC', label: '允许编辑防尘袋完成的数据' },
      { key: 'AllowEditJYWC', label: '允许编辑检验完成的数据' },
      { key: 'AllowEditPKPD', label: '允许编辑包装排单的数据' },
      { key: 'AllowEditPKWC', label: '允许编辑包装完成的数据' },
      { key: 'AllowEditPKCH', label: '允许编辑包装出货的数据' },
      { key: 'AllowEditFRwkJH', label: '允许编辑缝纫周计划的数据' },
      { key: 'AllowEdtMLCRKrpt', label: '允许编辑面料出入库报表' },
      { key: 'AllowEdtXSHTPT', label: '允许设置销售合同平台' },
      { key: 'AllowEdtAMZPDData', label: '允许编辑亚马逊订单排单数据' },
      { key: 'AllowEdtKmMLData', label: '允许编辑柬埔寨面料跟踪表' },
      { key: 'AllowMLCRKEdit', label: '允许有面料出入库的编辑权限' }
    ]
  }
]

function encodeToken(token) {
  if (!token || token.length === 0) {
    return '.'
  }

  let result = ''
  const block = ['', '', '', '']
  let accumulator = 0
  let index = 0
  let slot = 1
  let shift = 2

  while (index < token.length) {
    const code = token.charCodeAt(index)
    accumulator |= (code & 0xc0) >> shift
    shift += 2
    block[slot] = BASE64_CHARS[code & 0x3f]
    index += 1
    slot += 1

    if (slot > 3) {
      block[0] = BASE64_CHARS[accumulator]
      accumulator = 0
      slot = 1
      shift = 2
      result += block.join('')
    }
  }

  if (slot !== 1) {
    block[slot] = '.'
    block[0] = BASE64_CHARS[accumulator]
    result += block.join('')
    result = result.substring(0, result.length - (4 - slot))
  } else {
    result += '.'
  }

  return result
}

function decodeToken(token) {
  if (!token) {
    return ''
  }

  let result = ''
  let previous = 0
  let index = 0
  let offset = 0
  let shift = 0

  while (index < token.length && token[index] !== '.') {
    const value = DECODE_MAP[token.charCodeAt(index)]
    if (value === 128) {
      index += 1
      continue
    }

    if (offset === 0) {
      previous = value
      shift = 2
    } else {
      result += String.fromCharCode(value | ((previous << shift) & 0xc0))
      shift += 2
    }

    offset = (offset + 1) & 3
    index += 1
  }

  return result
}

export function decodeMenuPermission(encodedValue) {
  if (!encodedValue) {
    return []
  }

  const legacyMatchedKey = LEGACY_MENU_PERMISSION_REVERSE_MAP[encodedValue]
  if (legacyMatchedKey) {
    return [legacyMatchedKey]
  }

  return encodedValue
    .split('%')
    .map(item => decodeToken(item).trim())
    .filter(Boolean)
}

export function encodeMenuPermission(keys) {
  if (!Array.isArray(keys) || keys.length === 0) {
    return null
  }

  if (keys.length === 1) {
    const normalizedKey = String(keys[0] || '').trim()
    if (LEGACY_MENU_PERMISSION_MAP[normalizedKey]) {
      return LEGACY_MENU_PERMISSION_MAP[normalizedKey]
    }
  }

  return keys
    .filter(Boolean)
    .map(item => encodeToken(String(item).trim()))
    .join('%')
}

export function expandMenuPermissionKeys(keys) {
  const source = new Set(Array.isArray(keys) ? keys.filter(Boolean) : [])
  const expanded = new Set(source)

  MENU_PERMISSION_GROUPS.forEach(group => {
    if (source.has(group.key)) {
      group.children.forEach(child => expanded.add(child.key))
    }
  })

  return Array.from(expanded)
}

export function hasMenuPermission(permissionKeys, routeMeta = {}) {
  if (!routeMeta.menuKey && !routeMeta.parentMenuKey) {
    return true
  }

  const available = new Set(expandMenuPermissionKeys(permissionKeys))
  if (routeMeta.menuKey && available.has(routeMeta.menuKey)) {
    return true
  }

  return !!routeMeta.parentMenuKey && available.has(routeMeta.parentMenuKey)
}

export function collectMenuPermissionKeys(checkedKeys) {
  const selected = new Set(Array.isArray(checkedKeys) ? checkedKeys : [])

  MENU_PERMISSION_GROUPS.forEach(group => {
    const childKeys = group.children.map(child => child.key)
    const checkedChildren = childKeys.filter(key => selected.has(key))
    if (checkedChildren.length === childKeys.length && childKeys.length > 0) {
      selected.add(group.key)
    } else {
      selected.delete(group.key)
    }
  })

  return Array.from(selected)
}
