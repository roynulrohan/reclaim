import { useState } from 'react';
import { createFileRoute, redirect, useRouter, type SearchSchemaInput } from '@tanstack/react-router';
import { EllipsisIcon, PlusIcon } from 'lucide-react';
import { useAuth, type User } from '@/auth';
import { PageHeader } from '@/components/layout/page-header';
import { AccountDialog } from '@/components/staff/account-dialog';
import { DisableAccountDialog } from '@/components/staff/disable-account-dialog';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from '@/components/ui/dropdown-menu';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table';
import { api, type Page } from '@/lib/api';

const PAGE_SIZE = 10;

type OpenDialog = { type: 'add' } | { type: 'edit'; account: User } | { type: 'disable'; account: User } | null;

const StaffAccounts = () => {
    const accounts = Route.useLoaderData();
    const { page } = Route.useSearch();
    const navigate = Route.useNavigate();
    const router = useRouter();
    const { user } = useAuth();
    const [dialog, setDialog] = useState<OpenDialog>(null);

    const closeDialog = (open: boolean) => {
        if (!open) {
            setDialog(null);
        }
    };

    const enableAccount = async (account: User) => {
        await api.post(`/api/users/${account.id}/enable`);
        await router.invalidate();
    };

    return (
        <>
            <PageHeader title='Staff accounts' />
            <div className='flex flex-1 flex-col gap-4 p-4 pt-0'>
                <div className='flex justify-end'>
                    <Button onClick={() => setDialog({ type: 'add' })}>
                        <PlusIcon />
                        Add account
                    </Button>
                </div>

                <div className='rounded-lg border'>
                    <Table>
                        <TableHeader>
                            <TableRow>
                                <TableHead>Username</TableHead>
                                <TableHead>Role</TableHead>
                                <TableHead>Status</TableHead>
                                <TableHead>Created</TableHead>
                                <TableHead className='w-12'>
                                    <span className='sr-only'>Actions</span>
                                </TableHead>
                            </TableRow>
                        </TableHeader>
                        <TableBody>
                            {accounts.content.map((account) => (
                                <TableRow key={account.id}>
                                    <TableCell className='font-medium'>{account.username}</TableCell>
                                    <TableCell>{account.role === 'ADMIN' ? 'Admin' : 'Staff'}</TableCell>
                                    <TableCell>
                                        {account.enabled ? (
                                            <Badge className='bg-green-50 text-green-700 dark:bg-green-950 dark:text-green-300'>Active</Badge>
                                        ) : (
                                            <Badge className='bg-red-50 text-red-700 dark:bg-red-950 dark:text-red-300'>Disabled</Badge>
                                        )}
                                    </TableCell>
                                    <TableCell>{new Date(account.createdAt).toLocaleDateString('en-CA')}</TableCell>
                                    <TableCell>
                                        <DropdownMenu>
                                            <DropdownMenuTrigger render={<Button variant='ghost' size='icon' aria-label={`Actions for ${account.username}`} />}>
                                                <EllipsisIcon />
                                            </DropdownMenuTrigger>
                                            <DropdownMenuContent align='end'>
                                                <DropdownMenuItem onClick={() => setDialog({ type: 'edit', account })}>Edit</DropdownMenuItem>
                                                {account.enabled && account.id !== user?.id && (
                                                    <DropdownMenuItem variant='destructive' onClick={() => setDialog({ type: 'disable', account })}>
                                                        Disable
                                                    </DropdownMenuItem>
                                                )}
                                                {!account.enabled && <DropdownMenuItem onClick={() => enableAccount(account)}>Enable</DropdownMenuItem>}
                                            </DropdownMenuContent>
                                        </DropdownMenu>
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </div>

                <div className='flex items-center justify-end gap-2'>
                    <span className='text-sm text-muted-foreground'>
                        Page {page} of {accounts.page.totalPages}
                    </span>
                    <Button variant='outline' size='sm' disabled={page <= 1} onClick={() => navigate({ search: { page: page - 1 } })}>
                        Previous
                    </Button>
                    <Button variant='outline' size='sm' disabled={page >= accounts.page.totalPages} onClick={() => navigate({ search: { page: page + 1 } })}>
                        Next
                    </Button>
                </div>
            </div>

            {dialog?.type === 'add' && <AccountDialog open onOpenChange={closeDialog} />}
            {dialog?.type === 'edit' && <AccountDialog account={dialog.account} open onOpenChange={closeDialog} />}
            {dialog?.type === 'disable' && <DisableAccountDialog account={dialog.account} open onOpenChange={closeDialog} />}
        </>
    );
};

export const Route = createFileRoute('/_authenticated/staff')({
    validateSearch: (search: { page?: number } & SearchSchemaInput) => {
        const page = Number(search.page);
        return { page: Number.isInteger(page) && page > 0 ? page : 1 };
    },
    beforeLoad: ({ context }) => {
        if (context.auth.user?.role !== 'ADMIN') {
            throw redirect({ to: '/found-items' });
        }
    },
    loaderDeps: ({ search }) => ({ page: search.page }),
    loader: async ({ deps }) => {
        // The URL counts pages from 1, Spring Data counts from 0
        const response = await api.get<Page<User>>('/api/users', { params: { page: deps.page - 1, size: PAGE_SIZE } });
        return response.data;
    },
    component: StaffAccounts,
});
