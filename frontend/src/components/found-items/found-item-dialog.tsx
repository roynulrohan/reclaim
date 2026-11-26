import { useState, type FormEvent } from 'react';
import { useRouter } from '@tanstack/react-router';
import { Button } from '@/components/ui/button';
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog';
import { Field, FieldError, FieldGroup, FieldLabel } from '@/components/ui/field';
import { Input } from '@/components/ui/input';
import { Select, SelectContent, SelectGroup, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Textarea } from '@/components/ui/textarea';
import { api, errorMessage, type Category, type FoundItem, type Location } from '@/lib/api';

interface FoundItemDialogProps {
    item?: FoundItem;
    categories: Category[];
    locations: Location[];
    open: boolean;
    onOpenChange: (open: boolean) => void;
}

export function FoundItemDialog({ item, categories, locations, open, onOpenChange }: FoundItemDialogProps) {
    const router = useRouter();
    const [error, setError] = useState('');
    const [isPending, setIsPending] = useState(false);

    const isEdit = item !== undefined;
    const categoryItems = categories.map((category) => ({ label: category.name, value: String(category.id) }));
    const locationItems = locations.map((location) => ({ label: location.name, value: String(location.id) }));
    // The en-CA format is YYYY-MM-DD in local time
    const today = new Date().toLocaleDateString('en-CA');

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const form = new FormData(event.currentTarget);
        const body = {
            description: String(form.get('description')),
            dateFound: String(form.get('dateFound')),
            categoryId: Number(form.get('categoryId')),
            foundLocationId: Number(form.get('foundLocationId')),
            storageLocationId: Number(form.get('storageLocationId')),
        };

        setError('');
        setIsPending(true);
        try {
            if (isEdit) {
                await api.put(`/api/found-items/${item.id}`, body);
            } else {
                await api.post('/api/found-items', body);
            }
            await router.invalidate({ sync: true });
            onOpenChange(false);
        } catch (err) {
            setError(errorMessage(err));
        } finally {
            setIsPending(false);
        }
    };

    return (
        <Dialog open={open} onOpenChange={onOpenChange}>
            <DialogContent className='sm:max-w-md'>
                <DialogHeader>
                    <DialogTitle>{isEdit ? 'Edit item' : 'Record item'}</DialogTitle>
                    <DialogDescription>{isEdit ? 'Update the details or where the item is stored.' : 'New items are marked as In storage.'}</DialogDescription>
                </DialogHeader>
                <form onSubmit={handleSubmit}>
                    <FieldGroup>
                        <Field>
                            <FieldLabel htmlFor='description'>Description</FieldLabel>
                            <Textarea id='description' name='description' defaultValue={item?.description} placeholder='e.g. black leather wallet' required />
                        </Field>
                        <Field>
                            <FieldLabel htmlFor='dateFound'>Date found</FieldLabel>
                            <Input id='dateFound' name='dateFound' type='date' defaultValue={item?.dateFound} max={today} required />
                        </Field>
                        <Field>
                            <FieldLabel htmlFor='categoryId'>Category</FieldLabel>
                            <Select name='categoryId' items={categoryItems} defaultValue={item ? String(item.category.id) : null} required>
                                <SelectTrigger id='categoryId' className='w-full'>
                                    <SelectValue placeholder='Select a category' />
                                </SelectTrigger>
                                <SelectContent>
                                    <SelectGroup>
                                        {categoryItems.map((category) => (
                                            <SelectItem key={category.value} value={category.value}>
                                                {category.label}
                                            </SelectItem>
                                        ))}
                                    </SelectGroup>
                                </SelectContent>
                            </Select>
                        </Field>
                        <Field>
                            <FieldLabel htmlFor='foundLocationId'>Found at</FieldLabel>
                            <Select name='foundLocationId' items={locationItems} defaultValue={item ? String(item.foundLocation.id) : null} required>
                                <SelectTrigger id='foundLocationId' className='w-full'>
                                    <SelectValue placeholder='Select a location' />
                                </SelectTrigger>
                                <SelectContent>
                                    <SelectGroup>
                                        {locationItems.map((location) => (
                                            <SelectItem key={location.value} value={location.value}>
                                                {location.label}
                                            </SelectItem>
                                        ))}
                                    </SelectGroup>
                                </SelectContent>
                            </Select>
                        </Field>
                        <Field>
                            <FieldLabel htmlFor='storageLocationId'>Stored at</FieldLabel>
                            <Select name='storageLocationId' items={locationItems} defaultValue={item ? String(item.storageLocation.id) : null} required>
                                <SelectTrigger id='storageLocationId' className='w-full'>
                                    <SelectValue placeholder='Select a location' />
                                </SelectTrigger>
                                <SelectContent>
                                    <SelectGroup>
                                        {locationItems.map((location) => (
                                            <SelectItem key={location.value} value={location.value}>
                                                {location.label}
                                            </SelectItem>
                                        ))}
                                    </SelectGroup>
                                </SelectContent>
                            </Select>
                        </Field>
                        {error && <FieldError>{error}</FieldError>}
                    </FieldGroup>
                    <DialogFooter className='mt-6'>
                        <DialogClose render={<Button variant='outline' />}>Cancel</DialogClose>
                        <Button type='submit' disabled={isPending}>
                            {isPending ? 'Saving...' : 'Save'}
                        </Button>
                    </DialogFooter>
                </form>
            </DialogContent>
        </Dialog>
    );
}
