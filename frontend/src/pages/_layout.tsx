import { Outlet, NavLink } from "react-router-dom"

type LayoutProps = { showHeader?: boolean }

export default function Layout({ showHeader = false }: LayoutProps) {
  return (
    <div className="min-h-dvh flex flex-col bg-[#f5f5ef] text-[#103f40]">
      {showHeader && (
        <header className="h-14 border-b border-[#d9e4d9] flex items-center">
          <div className="mx-auto w-full max-w-7xl px-6 flex items-center justify-between">
            <nav className="flex items-center gap-4">
              <NavLink to="/" end
                className={({ isActive }) =>
                  `text-sm text-[#526c61] hover:text-[#1b5947] ${isActive ? "text-[#103f40] font-medium" : ""}`
                }
              >
                Home
              </NavLink>
            </nav>
          </div>
        </header>
      )}

      <main className="flex-1 flex">
        <div className="flex-1 mx-auto w-full max-w-7xl">
          <Outlet />
        </div>
      </main>
    </div>
  )
}