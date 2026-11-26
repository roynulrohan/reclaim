import { useState, type FormEvent } from 'react';
import { useRouter } from '@tanstack/react-router';
import { SearchIcon } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog';
import { Field, FieldError, FieldLabel } from '@/components/ui/field';
import { Input } from '@/components/ui/input';
import { api, errorMessage, type FoundItem, type Inquiry, type Page } from '@/lib/api';

interface LinkCandidateDialogProps {
    inquiry: Inquiry;
    open: boolean;
    onOpenChange: (open: boolean) => void;
}

export function LinkCandidateDialog({ inquiry, open, onOpenChange }: LinkCandidateDialogProps) {
    const router = useRouter();
    const [results, setResults] = useState<FoundItem[] | null>(null);
    const [error, setError] = useState('');
    const [isPending, setIsPending] = useState(false);

    const handleSearch = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const form = new FormData(event.currentTarget);

        setError('');
        try {
            const response = await api.get<Page<FoundItem>>('/api/found-items', {
                params: { description: String(form.get('description')) || undefined, status: 'IN_STORAGE', size: 10 },
            });
            setResults(response.data.content);
        } catch (err) {
            setError(errorMessage(err));
        }
    };

    const handleLink = async (item: FoundItem) => {
        setError('');
        setIsPending(true);
        try {
            await api.post(`/api/inquiries/${inquiry.id}/link`, { itemId: item.id });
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
            <DialogContent className='sm:max-w-lg'>
                <DialogHeader>
                    <DialogTitle>Link possible match</DialogTitle>
                    <DialogDescription>
                        Inquiry: {inquiry.itemDescription} ({inquiry.dateLost ? `lost ${inquiry.dateLost}` : 'date unknown'}).{' '}
                        {inquiry.candidate
                            ? `Linking another item replaces ${inquiry.candidate.description}.`
                            : 'Search the items in storage and link the one that looks right.'}
                    </DialogDescription>
                </DialogHeader>
                <form onSubmit={handleSearch} className='flex items-end gap-2'>
                    <Field>
                        <FieldLabel htmlFor='link-description'>Description</FieldLabel>
                        <Input id='link-description' name='description' placeholder='e.g. wallet' />
                    </Field>
                    <Button type='submit' variant='outline'>
                        <SearchIcon />
                        Search
                    </Button>
                </form>
                {results?.length === 0 && <p className='text-sm text-muted-foreground'>No items in storage match.</p>}
                {results && results.length > 0 && (
                    <ul className='max-h-72 divide-y overflow-y-auto rounded-lg border'>
                        {results.map((item) => (
                            <li key={item.id} className='flex items-center justify-between gap-4 p-3'>
                                <div className='min-w-0'>
                                    <p className='truncate text-sm font-medium'>{item.description}</p>
                                    <p className='text-sm text-muted-foreground'>
                                        {item.category.name}, found {item.dateFound} at {item.foundLocation.name}
                                    </p>
                                </div>
                                <Button size='sm' aria-label={`Link ${item.description}`} disabled={isPending} onClick={() => handleLink(item)}>
                                    Link
                                </Button>
                            </li>
                        ))}
                    </ul>
                )}
                {error && <FieldError>{error}</FieldError>}
                <DialogFooter>
                    <DialogClose render={<Button variant='outline' />}>Cancel</DialogClose>
                </DialogFooter>
            </DialogContent>
        </Dialog>
    );
}
