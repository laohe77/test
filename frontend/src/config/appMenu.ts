export interface AppMenuItem {
  path: string
  title: string
}

/** 侧边菜单。新增业务模块时在此数组增加一项，并与路由 path 对齐。 */
export const appMenuItems: AppMenuItem[] = [{ path: '/customers', title: '客户管理' }]
