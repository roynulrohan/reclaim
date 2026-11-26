import { useState, type FormEvent } from 'react';
import { useRouter } from '@tanstack/react-router';
import { Button } from '@/components/ui/button';
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog';
import { Field, FieldError, FieldGroup, FieldLabel } from '@/components/ui/field';
import { Input } from '@/components/ui/input';
import { Textarea } from '@/components/ui/textarea';
import { api, errorMessage, type Inquiry } from '@/lib/api';

interface InquiryDialogProps {
    inquiry?: Inquiry;
    open: boolean;
    onOpenChange: (open: boolean) => void;
}

export function InquiryDialog({ inquiry, open, onOpenChange }: InquiryDialogProps) {
    const router = useRouter();
    const [error, setError] = useState('');
    const [isPending, setIsPending] = useState(false);

    const isEdit = inquiry !== undefined;
    const today = new Date().toLocaleDateString('en-CA');

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const form = new FormData(event.currentTarget);
        const body = {
            itemDescription: String(form.get('itemDescription')),
            dateLost: String(form.get('dateLost')) || null,
            claimantName: String(form.get('claimantName')),
            claimantContact: String(form.get('claimantContact')),
            notes: String(form.get('notes')) || null,
        };

        setError('');
        setIsPending(true);
        try {
            if (isEdit) {
                await api.put(`/api/inquiries/${inquiry.id}`, body);
            } else {
                await api.post('/api/inquiries', body);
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
                    <DialogTitle>{isEdit ? 'Edit inquiry' : 'Record inquiry'}</DialogTitle>
                    <DialogDescription>{isEdit ? "Update the claimant's details or the notes." : 'New inquiries are marked as Open.'}</DialogDescription>
                </DialogHeader>
                <form onSubmit={handleSubmit}>
                    <FieldGroup>
                        <Field>
                            <FieldLabel htmlFor='itemDescription'>Item description</FieldLabel>
                            <Textarea
                                id='itemDescription'
                                name='itemDescription'
                                defaultValue={inquiry?.itemDescription}
                                placeholder='e.g. black leather wallet'
                                required
                            />
                        </Field>
                        <Field>
                            <FieldLabel htmlFor='dateLost'>Date lost (optional)</FieldLabel>
                            <Input id='dateLost' name='dateLost' type='date' defaultValue={inquiry?.dateLost ?? undefined} max={today} />
                        </Field>
                        <Field>
                            <FieldLabel htmlFor='claimantName'>Claimant name</FieldLabel>
                            <Input id='claimantName' name='claimantName' defaultValue={inquiry?.claimantName} maxLength={100} autoComplete='off' required />
                        </Field>
                        <Field>
                            <FieldLabel htmlFor='claimantContact'>Claimant contact</FieldLabel>
                            <Input
                                id='claimantContact'
                                name='claimantContact'
                                defaultValue={inquiry?.claimantContact}
                                placeholder='e.g. phone number or email'
                                maxLength={255}
                                autoComplete='off'
                                required
                            />
                        </Field>
                        <Field>
                            <FieldLabel htmlFor='notes'>Notes (optional)</FieldLabel>
                            <Textarea id='notes' name='notes' defaultValue={inquiry?.notes ?? undefined} />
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
