import { Link, useMatchRoute, type LinkProps } from '@tanstack/react-router';
import { ClipboardListIcon, HandshakeIcon, LayoutDashboardIcon, MapPinIcon, PackageSearchIcon, TagIcon, UsersIcon, type LucideIcon } from 'lucide-react';
import { useAuth } from '@/auth';
import { SidebarGroup, SidebarGroupLabel, SidebarMenu, SidebarMenuButton, SidebarMenuItem } from '@/components/ui/sidebar';

interface NavItem {
    title: string;
    to: LinkProps['to'];
    icon: LucideIcon;
}

const navItems: NavItem[] = [
    { title: 'Dashboard', to: '/dashboard', icon: LayoutDashboardIcon },
    { title: 'Found items', to: '/found-items', icon: PackageSearchIcon },
    { title: 'Inquiries', to: '/inquiries', icon: ClipboardListIcon },
    { title: 'Returns', to: '/returns', icon: HandshakeIcon },
];

const settingsItems: NavItem[] = [
    { title: 'Categories', to: '/categories', icon: TagIcon },
    { title: 'Locations', to: '/locations', icon: MapPinIcon },
];

const adminItems: NavItem[] = [{ title: 'Staff accounts', to: '/staff', icon: UsersIcon }];

function NavGroup({ label, items }: { label: string; items: NavItem[] }) {
    const matchRoute = useMatchRoute();

    return (
        <SidebarGroup>
            <SidebarGroupLabel>{label}</SidebarGroupLabel>
            <SidebarMenu>
                {items.map((item) => (
                    <SidebarMenuItem key={item.title}>
                        <SidebarMenuButton render={<Link to={item.to} />} isActive={!!matchRoute({ to: item.to })} tooltip={item.title}>
                            <item.icon />
                            <span>{item.title}</span>
                        </SidebarMenuButton>
                    </SidebarMenuItem>
                ))}
            </SidebarMenu>
        </SidebarGroup>
    );
}

export function NavMain() {
    const { user } = useAuth();

    return (
        <>
            <NavGroup label='Records' items={navItems} />
            <NavGroup label='Settings' items={settingsItems} />
            {user?.role === 'ADMIN' && <NavGroup label='Admin' items={adminItems} />}
        </>
    );
}
