import { useState } from 'react';
import { createFileRoute } from '@tanstack/react-router';
import { EllipsisIcon, PlusIcon } from 'lucide-react';
import { CategoryDialog } from '@/components/categories/category-dialog';
import { PageHeader } from '@/components/layout/page-header';
import { Button } from '@/components/ui/button';
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from '@/components/ui/dropdown-menu';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table';
import { api, type Category } from '@/lib/api';

type OpenDialog = { type: 'add' } | { type: 'rename'; category: Category } | null;

const Categories = () => {
    const categories = Route.useLoaderData();
    const [dialog, setDialog] = useState<OpenDialog>(null);

    const closeDialog = (open: boolean) => {
        if (!open) {
            setDialog(null);
        }
    };

    return (
        <>
            <PageHeader title='Categories' />
            <div className='flex flex-1 flex-col gap-4 p-4 pt-0'>
                <div className='flex justify-end'>
                    <Button onClick={() => setDialog({ type: 'add' })}>
                        <PlusIcon />
                        Add category
                    </Button>
                </div>

                <div className='rounded-lg border'>
                    <Table>
                        <TableHeader>
                            <TableRow>
                                <TableHead>Name</TableHead>
                                <TableHead className='w-12'>
                                    <span className='sr-only'>Actions</span>
                                </TableHead>
                            </TableRow>
                        </TableHeader>
                        <TableBody>
                            {categories.length === 0 && (
                                <TableRow>
                                    <TableCell colSpan={2} className='h-24 text-center text-muted-foreground'>
                                        No categories yet.
                                    </TableCell>
                                </TableRow>
                            )}
                            {categories.map((category) => (
                                <TableRow key={category.id}>
                                    <TableCell className='font-medium'>{category.name}</TableCell>
                                    <TableCell>
                                        <DropdownMenu>
                                            <DropdownMenuTrigger render={<Button variant='ghost' size='icon' aria-label={`Actions for ${category.name}`} />}>
                                                <EllipsisIcon />
                                            </DropdownMenuTrigger>
                                            <DropdownMenuContent align='end'>
                                                <DropdownMenuItem onClick={() => setDialog({ type: 'rename', category })}>Rename</DropdownMenuItem>
                                            </DropdownMenuContent>
                                        </DropdownMenu>
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </div>
            </div>

            {dialog?.type === 'add' && <CategoryDialog open onOpenChange={closeDialog} />}
            {dialog?.type === 'rename' && <CategoryDialog category={dialog.category} open onOpenChange={closeDialog} />}
        </>
    );
};

export const Route = createFileRoute('/_authenticated/categories')({
    loader: async () => {
        const response = await api.get<Category[]>('/api/categories');
        return response.data;
    },
    component: Categories,
});
