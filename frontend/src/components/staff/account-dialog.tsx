import { useState, type FormEvent } from 'react';
import { useRouter } from '@tanstack/react-router';
import { useAuth, type User } from '@/auth';
import { Button } from '@/components/ui/button';
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui/dialog';
import { Field, FieldDescription, FieldError, FieldGroup, FieldLabel } from '@/components/ui/field';
import { Input } from '@/components/ui/input';
import { Select, SelectContent, SelectGroup, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { api, errorMessage } from '@/lib/api';

const roles = [
    { label: 'Staff', value: 'STAFF' },
    { label: 'Admin', value: 'ADMIN' },
];

interface AccountDialogProps {
    account?: User;
    open: boolean;
    onOpenChange: (open: boolean) => void;
}

export function AccountDialog({ account, open, onOpenChange }: AccountDialogProps) {
    const router = useRouter();
    const { user } = useAuth();
    const [error, setError] = useState('');
    const [isPending, setIsPending] = useState(false);

    const isEdit = account !== undefined;
    const isOwnAccount = account?.id === user?.id;

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const form = new FormData(event.currentTarget);
        const password = String(form.get('password'));
        const body = {
            username: String(form.get('username')),
            role: isOwnAccount ? account?.role : String(form.get('role')),
            password: password === '' ? undefined : password,
        };

        setError('');
        setIsPending(true);
        try {
            if (isEdit) {
                await api.put(`/api/users/${account.id}`, body);
            } else {
                await api.post('/api/users', body);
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
                    <DialogTitle>{isEdit ? 'Edit account' : 'Add account'}</DialogTitle>
                    <DialogDescription>
                        {isEdit ? 'Leave the password empty to keep the current one.' : "They'll log in with this username and password."}
                    </DialogDescription>
                </DialogHeader>
                <form onSubmit={handleSubmit}>
                    <FieldGroup>
                        <Field>
                            <FieldLabel htmlFor='username'>Username</FieldLabel>
                            <Input id='username' name='username' defaultValue={account?.username} maxLength={50} autoComplete='off' required />
                        </Field>
                        <Field>
                            <FieldLabel htmlFor='role'>Role</FieldLabel>
                            <Select name='role' items={roles} defaultValue={account?.role ?? 'STAFF'} disabled={isOwnAccount}>
                                <SelectTrigger id='role' className='w-full'>
                                    <SelectValue />
                                </SelectTrigger>
                                <SelectContent>
                                    <SelectGroup>
                                        {roles.map((role) => (
                                            <SelectItem key={role.value} value={role.value}>
                                                {role.label}
                                            </SelectItem>
                                        ))}
                                    </SelectGroup>
                                </SelectContent>
                            </Select>
                            {isOwnAccount && <FieldDescription>You can't change your own role.</FieldDescription>}
                        </Field>
                        <Field>
                            <FieldLabel htmlFor='password'>{isEdit ? 'New password' : 'Password'}</FieldLabel>
                            <Input id='password' name='password' type='password' autoComplete='new-password' minLength={8} maxLength={72} required={!isEdit} />
                            <FieldDescription>At least 8 characters.</FieldDescription>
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
