import { useState } from 'react';
import { createFileRoute, type SearchSchemaInput } from '@tanstack/react-router';
import { EllipsisIcon, PlusIcon } from 'lucide-react';
import { FoundItemDialog } from '@/components/found-items/found-item-dialog';
import { FoundItemFilters, type FoundItemSearchFilters } from '@/components/found-items/found-item-filters';
import { PageHeader } from '@/components/layout/page-header';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from '@/components/ui/dropdown-menu';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table';
import { api, type Category, type FoundItem, type Location, type Page } from '@/lib/api';

const PAGE_SIZE = 10;

type OpenDialog = { type: 'add' } | { type: 'edit'; item: FoundItem } | null;

const FoundItems = () => {
    const { items, categories, locations } = Route.useLoaderData();
    const { page, ...filters } = Route.useSearch();
    const navigate = Route.useNavigate();
    const [dialog, setDialog] = useState<OpenDialog>(null);
    const [resetCount, setResetCount] = useState(0);
    const [hasSearched, setHasSearched] = useState(false);

    const clearFilters = () => {
        setResetCount((count) => count + 1);
        setHasSearched(true);
        navigate({ search: {} });
    };

    const closeDialog = (open: boolean) => {
        if (!open) {
            setDialog(null);
        }
    };

    return (
        <>
            <PageHeader title='Found items' />
            <div className='flex flex-1 flex-col gap-4 p-4 pt-0'>
                <div className='flex justify-end'>
                    <Button onClick={() => setDialog({ type: 'add' })}>
                        <PlusIcon />
                        Record item
                    </Button>
                </div>

                {/* A new key resets the form, so focus the description again after a search or clear */}
                <FoundItemFilters
                    key={`${resetCount}-${JSON.stringify(filters)}`}
                    filters={filters}
                    categories={categories}
                    locations={locations}
                    onClear={clearFilters}
                    onSearch={() => setHasSearched(true)}
                    autoFocus={hasSearched}
                />

                <div className='rounded-lg border'>
                    <Table>
                        <TableHeader>
                            <TableRow>
                                <TableHead>Description</TableHead>
                                <TableHead>Category</TableHead>
                                <TableHead>Found at</TableHead>
                                <TableHead>Stored at</TableHead>
                                <TableHead>Date found</TableHead>
                                <TableHead>Status</TableHead>
                                <TableHead className='w-12'>
                                    <span className='sr-only'>Actions</span>
                                </TableHead>
                            </TableRow>
                        </TableHeader>
                        <TableBody>
                            {items.content.length === 0 && (
                                <TableRow>
                                    <TableCell colSpan={7} className='h-24 text-center text-muted-foreground'>
                                        No items found.
                                    </TableCell>
                                </TableRow>
                            )}
                            {items.content.map((item) => (
                                <TableRow key={item.id}>
                                    <TableCell className='max-w-xs truncate font-medium'>{item.description}</TableCell>
                                    <TableCell>{item.category.name}</TableCell>
                                    <TableCell>{item.foundLocation.name}</TableCell>
                                    <TableCell>{item.storageLocation.name}</TableCell>
                                    <TableCell>{item.dateFound}</TableCell>
                                    <TableCell>
                                        {item.status === 'IN_STORAGE' ? (
                                            <Badge className='bg-amber-50 text-amber-700 dark:bg-amber-950 dark:text-amber-300'>In storage</Badge>
                                        ) : (
                                            <Badge className='bg-green-50 text-green-700 dark:bg-green-950 dark:text-green-300'>Returned</Badge>
                                        )}
                                    </TableCell>
                                    <TableCell>
                                        <DropdownMenu>
                                            <DropdownMenuTrigger render={<Button variant='ghost' size='icon' aria-label={`Actions for ${item.description}`} />}>
                                                <EllipsisIcon />
                                            </DropdownMenuTrigger>
                                            <DropdownMenuContent align='end'>
                                                <DropdownMenuItem onClick={() => setDialog({ type: 'edit', item })}>Edit</DropdownMenuItem>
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
                        Page {page} of {Math.max(items.page.totalPages, 1)}
                    </span>
                    <Button variant='outline' size='sm' disabled={page <= 1} onClick={() => navigate({ search: (prev) => ({ ...prev, page: page - 1 }) })}>
                        Previous
                    </Button>
                    <Button
                        variant='outline'
                        size='sm'
                        disabled={page >= items.page.totalPages}
                        onClick={() => navigate({ search: (prev) => ({ ...prev, page: page + 1 }) })}>
                        Next
                    </Button>
                </div>
            </div>

            {dialog?.type === 'add' && <FoundItemDialog categories={categories} locations={locations} open onOpenChange={closeDialog} />}
            {dialog?.type === 'edit' && <FoundItemDialog item={dialog.item} categories={categories} locations={locations} open onOpenChange={closeDialog} />}
        </>
    );
};

export const Route = createFileRoute('/_authenticated/found-items')({
    validateSearch: (search: { page?: number } & FoundItemSearchFilters & SearchSchemaInput) => {
        const page = Number(search.page);
        return {
            page: Number.isInteger(page) && page > 0 ? page : 1,
            description: search.description || undefined,
            categoryId: Number(search.categoryId) || undefined,
            locationId: Number(search.locationId) || undefined,
            status: search.status || undefined,
            dateFrom: search.dateFrom || undefined,
            dateTo: search.dateTo || undefined,
        };
    },
    loaderDeps: ({ search }) => search,
    loader: async ({ deps: { page, ...filters } }) => {
        const [items, categories, locations] = await Promise.all([
            api.get<Page<FoundItem>>('/api/found-items', { params: { ...filters, page: page - 1, size: PAGE_SIZE } }),
            api.get<Category[]>('/api/categories'),
            api.get<Location[]>('/api/locations'),
        ]);
        return { items: items.data, categories: categories.data, locations: locations.data };
    },
    component: FoundItems,
});
