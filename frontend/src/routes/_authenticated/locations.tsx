import { useState } from 'react';
import { createFileRoute } from '@tanstack/react-router';
import { EllipsisIcon, PlusIcon } from 'lucide-react';
import { LocationDialog } from '@/components/locations/location-dialog';
import { PageHeader } from '@/components/layout/page-header';
import { Button } from '@/components/ui/button';
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from '@/components/ui/dropdown-menu';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table';
import { api, type Location } from '@/lib/api';

type OpenDialog = { type: 'add' } | { type: 'rename'; location: Location } | null;

const Locations = () => {
    const locations = Route.useLoaderData();
    const [dialog, setDialog] = useState<OpenDialog>(null);

    const closeDialog = (open: boolean) => {
        if (!open) {
            setDialog(null);
        }
    };

    return (
        <>
            <PageHeader title='Locations' />
            <div className='flex flex-1 flex-col gap-4 p-4 pt-0'>
                <div className='flex justify-end'>
                    <Button onClick={() => setDialog({ type: 'add' })}>
                        <PlusIcon />
                        Add location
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
                            {locations.length === 0 && (
                                <TableRow>
                                    <TableCell colSpan={2} className='h-24 text-center text-muted-foreground'>
                                        No locations yet.
                                    </TableCell>
                                </TableRow>
                            )}
                            {locations.map((location) => (
                                <TableRow key={location.id}>
                                    <TableCell className='font-medium'>{location.name}</TableCell>
                                    <TableCell>
                                        <DropdownMenu>
                                            <DropdownMenuTrigger render={<Button variant='ghost' size='icon' aria-label={`Actions for ${location.name}`} />}>
                                                <EllipsisIcon />
                                            </DropdownMenuTrigger>
                                            <DropdownMenuContent align='end'>
                                                <DropdownMenuItem onClick={() => setDialog({ type: 'rename', location })}>Rename</DropdownMenuItem>
                                            </DropdownMenuContent>
                                        </DropdownMenu>
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </div>
            </div>

            {dialog?.type === 'add' && <LocationDialog open onOpenChange={closeDialog} />}
            {dialog?.type === 'rename' && <LocationDialog location={dialog.location} open onOpenChange={closeDialog} />}
        </>
    );
};

export const Route = createFileRoute('/_authenticated/locations')({
    loader: async () => {
        const response = await api.get<Location[]>('/api/locations');
        return response.data;
    },
    component: Locations,
});
