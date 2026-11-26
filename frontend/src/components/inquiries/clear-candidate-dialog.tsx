import { useState, type FormEvent } from 'react';
import { useRouter } from '@tanstack/react-router';
import { Button } from '@/components/ui/button';
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog';
import { Field, FieldDescription, FieldError, FieldGroup, FieldLabel } from '@/components/ui/field';
import { Textarea } from '@/components/ui/textarea';
import { api, errorMessage, type Inquiry } from '@/lib/api';

interface ClearCandidateDialogProps {
    inquiry: Inquiry;
    open: boolean;
    onOpenChange: (open: boolean) => void;
}

export function ClearCandidateDialog({ inquiry, open, onOpenChange }: ClearCandidateDialogProps) {
    const router = useRouter();
    const [error, setError] = useState('');
    const [isPending, setIsPending] = useState(false);

    const handleClear = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const form = new FormData(event.currentTarget);

        setError('');
        setIsPending(true);
        try {
            await api.post(`/api/inquiries/${inquiry.id}/clear`, { note: String(form.get('note')) });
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
            <DialogContent className='sm:max-w-sm'>
                <DialogHeader>
                    <DialogTitle>Clear possible match?</DialogTitle>
                    <DialogDescription>This inquiry will no longer be linked to {inquiry.candidate?.description}.</DialogDescription>
                </DialogHeader>
                <form onSubmit={handleClear}>
                    <FieldGroup>
                        <Field>
                            <FieldLabel htmlFor='clear-note'>Note (optional)</FieldLabel>
                            <Textarea id='clear-note' name='note' placeholder='e.g. their wallet is black, not brown' />
                            <FieldDescription>The note is added to the inquiry's notes.</FieldDescription>
                        </Field>
                        {error && <FieldError>{error}</FieldError>}
                    </FieldGroup>
                    <DialogFooter className='mt-6'>
                        <DialogClose render={<Button variant='outline' />}>Cancel</DialogClose>
                        <Button type='submit' disabled={isPending}>
                            {isPending ? 'Clearing...' : 'Clear'}
                        </Button>
                    </DialogFooter>
                </form>
            </DialogContent>
        </Dialog>
    );
}
