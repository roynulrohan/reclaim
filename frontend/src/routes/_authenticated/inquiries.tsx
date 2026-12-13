import { useState } from 'react';
import { createFileRoute, type SearchSchemaInput } from '@tanstack/react-router';
import { EllipsisIcon, PlusIcon } from 'lucide-react';
import { ClearCandidateDialog } from '@/components/inquiries/clear-candidate-dialog';
import { InquiryDialog } from '@/components/inquiries/inquiry-dialog';
import { LinkCandidateDialog } from '@/components/inquiries/link-candidate-dialog';
import { RecordReturnDialog } from '@/components/inquiries/record-return-dialog';
import { PageHeader } from '@/components/layout/page-header';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from '@/components/ui/dropdown-menu';
import { Field, FieldLabel } from '@/components/ui/field';
import { Select, SelectContent, SelectGroup, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table';
import { api, type Inquiry, type InquiryStatus, type Page } from '@/lib/api';

const PAGE_SIZE = 10;

const statuses: { label: string; value: InquiryStatus | null }[] = [
    { label: 'All', value: null },
    { label: 'Open', value: 'OPEN' },
    { label: 'Closed', value: 'CLOSED' },
];

type OpenDialog =
    | { type: 'add' }
    | { type: 'edit'; inquiry: Inquiry }
    | { type: 'link'; inquiry: Inquiry }
    | { type: 'clear'; inquiry: Inquiry }
    | { type: 'return'; inquiry: Inquiry }
    | null;

const Inquiries = () => {
    const inquiries = Route.useLoaderData();
    const { page, status } = Route.useSearch();
    const navigate = Route.useNavigate();
    const [dialog, setDialog] = useState<OpenDialog>(null);

    const closeDialog = (open: boolean) => {
        if (!open) {
            setDialog(null);
        }
    };

    return (
        <>
            <PageHeader title='Inquiries' />
            <div className='flex flex-1 flex-col gap-4 p-4 pt-0'>
                <div className='flex items-end justify-between gap-4'>
                    <Field className='w-40'>
                        <FieldLabel htmlFor='filter-status'>Status</FieldLabel>
                        <Select items={statuses} value={status ?? null} onValueChange={(value) => navigate({ search: { status: value ?? undefined } })}>
                            <SelectTrigger id='filter-status' className='w-full'>
                                <SelectValue />
                            </SelectTrigger>
                            <SelectContent>
                                <SelectGroup>
                                    {statuses.map((item) => (
                                        <SelectItem key={item.label} value={item.value}>
                                            {item.label}
                                        </SelectItem>
                                    ))}
                                </SelectGroup>
                            </SelectContent>
                        </Select>
                    </Field>
                    <Button onClick={() => setDialog({ type: 'add' })}>
                        <PlusIcon />
                        Record inquiry
                    </Button>
                </div>

                <div className='rounded-lg border'>
                    <Table>
                        <TableHeader>
                            <TableRow>
                                <TableHead>Item description</TableHead>
                                <TableHead>Claimant</TableHead>
                                <TableHead>Date lost</TableHead>
                                <TableHead>Status</TableHead>
                                <TableHead>Possible match</TableHead>
                                <TableHead className='w-12'>
                                    <span className='sr-only'>Actions</span>
                                </TableHead>
                            </TableRow>
                        </TableHeader>
                        <TableBody>
                            {inquiries.content.length === 0 && (
                                <TableRow>
                                    <TableCell colSpan={6} className='h-24 text-center text-muted-foreground'>
                                        No inquiries found.
                                    </TableCell>
                                </TableRow>
                            )}
                            {inquiries.content.map((inquiry) => (
                                <TableRow key={inquiry.id}>
                                    <TableCell className='max-w-xs truncate font-medium'>{inquiry.itemDescription}</TableCell>
                                    <TableCell>{inquiry.claimantName}</TableCell>
                                    <TableCell>{inquiry.dateLost ?? '-'}</TableCell>
                                    <TableCell>
                                        {inquiry.status === 'OPEN' ? (
                                            <Badge className='bg-blue-50 text-blue-700 dark:bg-blue-950 dark:text-blue-300'>Open</Badge>
                                        ) : (
                                            <Badge variant='secondary'>Closed</Badge>
                                        )}
                                    </TableCell>
                                    <TableCell className='max-w-xs truncate'>{inquiry.candidate?.description ?? '-'}</TableCell>
                                    <TableCell>
                                        <DropdownMenu>
                                            <DropdownMenuTrigger
                                                render={<Button variant='ghost' size='icon' aria-label={`Actions for ${inquiry.itemDescription}`} />}>
                                                <EllipsisIcon />
                                            </DropdownMenuTrigger>
                                            <DropdownMenuContent className='w-48' align='end'>
                                                <DropdownMenuItem onClick={() => setDialog({ type: 'edit', inquiry })}>Edit</DropdownMenuItem>
                                                {inquiry.status === 'OPEN' && (
                                                    <>
                                                        <DropdownMenuItem onClick={() => setDialog({ type: 'link', inquiry })}>
                                                            Link possible match
                                                        </DropdownMenuItem>
                                                        {inquiry.candidate && (
                                                            <>
                                                                <DropdownMenuItem onClick={() => setDialog({ type: 'clear', inquiry })}>
                                                                    Clear possible match
                                                                </DropdownMenuItem>
                                                                <DropdownMenuItem onClick={() => setDialog({ type: 'return', inquiry })}>
                                                                    Record return
                                                                </DropdownMenuItem>
                                                            </>
                                                        )}
                                                    </>
                                                )}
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
                        Page {page} of {Math.max(inquiries.page.totalPages, 1)}
                    </span>
                    <Button variant='outline' size='sm' disabled={page <= 1} onClick={() => navigate({ search: (prev) => ({ ...prev, page: page - 1 }) })}>
                        Previous
                    </Button>
                    <Button
                        variant='outline'
                        size='sm'
                        disabled={page >= inquiries.page.totalPages}
                        onClick={() => navigate({ search: (prev) => ({ ...prev, page: page + 1 }) })}>
                        Next
                    </Button>
                </div>
            </div>

            {dialog?.type === 'add' && <InquiryDialog open onOpenChange={closeDialog} />}
            {dialog?.type === 'edit' && <InquiryDialog inquiry={dialog.inquiry} open onOpenChange={closeDialog} />}
            {dialog?.type === 'link' && <LinkCandidateDialog inquiry={dialog.inquiry} open onOpenChange={closeDialog} />}
            {dialog?.type === 'clear' && <ClearCandidateDialog inquiry={dialog.inquiry} open onOpenChange={closeDialog} />}
            {dialog?.type === 'return' && <RecordReturnDialog inquiry={dialog.inquiry} open onOpenChange={closeDialog} />}
        </>
    );
};

export const Route = createFileRoute('/_authenticated/inquiries')({
    validateSearch: (search: { page?: number; status?: InquiryStatus } & SearchSchemaInput) => {
        const page = Number(search.page);
        return {
            page: Number.isInteger(page) && page > 0 ? page : 1,
            status: search.status || undefined,
        };
    },
    loaderDeps: ({ search }) => search,
    loader: async ({ deps: { page, status } }) => {
        const response = await api.get<Page<Inquiry>>('/api/inquiries', { params: { status, page: page - 1, size: PAGE_SIZE } });
        return response.data;
    },
    component: Inquiries,
});
