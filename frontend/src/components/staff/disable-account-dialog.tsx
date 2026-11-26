import { useState } from 'react';
import { useRouter } from '@tanstack/react-router';
import type { User } from '@/auth';
import { Button } from '@/components/ui/button';
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog';
import { FieldError } from '@/components/ui/field';
import { api, errorMessage } from '@/lib/api';

interface DisableAccountDialogProps {
    account: User;
    open: boolean;
    onOpenChange: (open: boolean) => void;
}

export function DisableAccountDialog({ account, open, onOpenChange }: DisableAccountDialogProps) {
    const router = useRouter();
    const [error, setError] = useState('');
    const [isPending, setIsPending] = useState(false);

    const handleDisable = async () => {
        setError('');
        setIsPending(true);
        try {
            await api.post(`/api/users/${account.id}/disable`);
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
                    <DialogTitle>Disable {account.username}?</DialogTitle>
                    <DialogDescription>They won't be able to log in anymore.</DialogDescription>
                </DialogHeader>
                {error && <FieldError>{error}</FieldError>}
                <DialogFooter>
                    <DialogClose render={<Button variant='outline' />}>Cancel</DialogClose>
                    <Button variant='destructive' onClick={handleDisable} disabled={isPending}>
                        {isPending ? 'Disabling...' : 'Disable'}
                    </Button>
                </DialogFooter>
            </DialogContent>
        </Dialog>
    );
}
