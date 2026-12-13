import { useState, type FormEvent } from 'react';
import { useRouter } from '@tanstack/react-router';
import { Button } from '@/components/ui/button';
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog';
import { Field, FieldError, FieldGroup, FieldLabel } from '@/components/ui/field';
import { Textarea } from '@/components/ui/textarea';
import { api, errorMessage, type Inquiry } from '@/lib/api';

interface RecordReturnDialogProps {
    inquiry: Inquiry;
    open: boolean;
    onOpenChange: (open: boolean) => void;
}

export function RecordReturnDialog({ inquiry, open, onOpenChange }: RecordReturnDialogProps) {
    const router = useRouter();
    const [error, setError] = useState('');
    const [isPending, setIsPending] = useState(false);

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const form = new FormData(event.currentTarget);

        setError('');
        setIsPending(true);
        try {
            await api.post('/api/returns', { inquiryId: inquiry.id, verificationNotes: String(form.get('verificationNotes')) });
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
                    <DialogTitle>Record return</DialogTitle>
                    <DialogDescription>
                        Return {inquiry.candidate?.description} to {inquiry.claimantName}. The item will be marked as Returned and the inquiry will be closed.
                    </DialogDescription>
                </DialogHeader>
                <form onSubmit={handleSubmit}>
                    <FieldGroup>
                        <Field>
                            <FieldLabel htmlFor='verificationNotes'>How was ownership verified?</FieldLabel>
                            <Textarea id='verificationNotes' name='verificationNotes' placeholder='e.g. showed their student card' required />
                        </Field>
                        {error && <FieldError>{error}</FieldError>}
                    </FieldGroup>
                    <DialogFooter className='mt-6'>
                        <DialogClose render={<Button variant='outline' />}>Cancel</DialogClose>
                        <Button type='submit' disabled={isPending}>
                            {isPending ? 'Recording...' : 'Record return'}
                        </Button>
                    </DialogFooter>
                </form>
            </DialogContent>
        </Dialog>
    );
}
