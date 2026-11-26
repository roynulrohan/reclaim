import { useState, type FormEvent } from 'react';
import { useRouter } from '@tanstack/react-router';
import { Button } from '@/components/ui/button';
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog';
import { Field, FieldError, FieldGroup, FieldLabel } from '@/components/ui/field';
import { Input } from '@/components/ui/input';
import { api, errorMessage, type Location } from '@/lib/api';

interface LocationDialogProps {
    location?: Location;
    open: boolean;
    onOpenChange: (open: boolean) => void;
}

export function LocationDialog({ location, open, onOpenChange }: LocationDialogProps) {
    const router = useRouter();
    const [error, setError] = useState('');
    const [isPending, setIsPending] = useState(false);

    const isRename = location !== undefined;

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const form = new FormData(event.currentTarget);
        const body = { name: String(form.get('name')) };

        setError('');
        setIsPending(true);
        try {
            if (isRename) {
                await api.put(`/api/locations/${location.id}`, body);
            } else {
                await api.post('/api/locations', body);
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
                    <DialogTitle>{isRename ? 'Rename location' : 'Add location'}</DialogTitle>
                    <DialogDescription>
                        {isRename ? 'Found items at this location will show the new name.' : 'For example: Front desk, Library or Gym.'}
                    </DialogDescription>
                </DialogHeader>
                <form onSubmit={handleSubmit}>
                    <FieldGroup>
                        <Field>
                            <FieldLabel htmlFor='name'>Name</FieldLabel>
                            <Input id='name' name='name' defaultValue={location?.name} maxLength={100} autoComplete='off' required />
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
