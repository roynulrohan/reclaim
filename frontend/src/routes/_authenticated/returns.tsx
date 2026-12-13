import { createFileRoute, type SearchSchemaInput } from '@tanstack/react-router';
import { PageHeader } from '@/components/layout/page-header';
import { Button } from '@/components/ui/button';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table';
import { api, type Page, type ReturnRecord } from '@/lib/api';

const PAGE_SIZE = 10;

const Returns = () => {
    const returns = Route.useLoaderData();
    const { page } = Route.useSearch();
    const navigate = Route.useNavigate();

    return (
        <>
            <PageHeader title='Returns' />
            <div className='flex flex-1 flex-col gap-4 p-4 pt-0'>
                <div className='rounded-lg border'>
                    <Table>
                        <TableHeader>
                            <TableRow>
                                <TableHead>Item</TableHead>
                                <TableHead>Claimant</TableHead>
                                <TableHead>Completed by</TableHead>
                                <TableHead>Returned</TableHead>
                                <TableHead>Verification notes</TableHead>
                            </TableRow>
                        </TableHeader>
                        <TableBody>
                            {returns.content.length === 0 && (
                                <TableRow>
                                    <TableCell colSpan={5} className='h-24 text-center text-muted-foreground'>
                                        No returns recorded yet.
                                    </TableCell>
                                </TableRow>
                            )}
                            {returns.content.map((record) => (
                                <TableRow key={record.id}>
                                    <TableCell className='max-w-xs truncate font-medium'>{record.itemDescription}</TableCell>
                                    <TableCell>{record.claimantName}</TableCell>
                                    <TableCell>{record.completedBy}</TableCell>
                                    <TableCell>{new Date(record.returnedAt).toLocaleString('en-CA', { dateStyle: 'short', timeStyle: 'short' })}</TableCell>
                                    <TableCell className='whitespace-pre-wrap'>{record.verificationNotes}</TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </div>

                <div className='flex items-center justify-end gap-2'>
                    <span className='text-sm text-muted-foreground'>
                        Page {page} of {Math.max(returns.page.totalPages, 1)}
                    </span>
                    <Button variant='outline' size='sm' disabled={page <= 1} onClick={() => navigate({ search: { page: page - 1 } })}>
                        Previous
                    </Button>
                    <Button variant='outline' size='sm' disabled={page >= returns.page.totalPages} onClick={() => navigate({ search: { page: page + 1 } })}>
                        Next
                    </Button>
                </div>
            </div>
        </>
    );
};

export const Route = createFileRoute('/_authenticated/returns')({
    validateSearch: (search: { page?: number } & SearchSchemaInput) => {
        const page = Number(search.page);
        return { page: Number.isInteger(page) && page > 0 ? page : 1 };
    },
    loaderDeps: ({ search }) => ({ page: search.page }),
    loader: async ({ deps }) => {
        const response = await api.get<Page<ReturnRecord>>('/api/returns', { params: { page: deps.page - 1, size: PAGE_SIZE } });
        return response.data;
    },
    component: Returns,
});
