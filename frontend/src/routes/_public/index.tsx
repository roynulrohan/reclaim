import { createFileRoute, Link } from '@tanstack/react-router';
import { cn } from 'cn';
import { useAuth } from '@/auth';
import { buttonVariants } from '@/components/ui/button';
import foundItemsDark from '@/assets/found-items-dark.png';
import foundItemsLight from '@/assets/found-items-light.png';

const features = [
    {
        title: 'Record found items',
        description: "Log each item that gets turned in: what it is, its category, when and where it was found, and where it's stored.",
    },
    {
        title: 'Record inquiries',
        description: 'When someone comes looking for something they lost, write down what it was, when they lost it and how to reach them.',
    },
    {
        title: 'Search found items',
        description: 'Filter the items by description, category, location, status or the date they were found.',
    },
    {
        title: 'Link a possible match',
        description: 'From an inquiry, search the items in storage and link the one that looks like theirs.',
    },
    {
        title: 'Record a return',
        description: 'Once the claimant proves the item is theirs, note how they proved it and hand it back.',
    },
];

const Index = () => {
    const { isAuthenticated } = useAuth();

    return (
        <>
            <section className='my-auto flex flex-col items-center gap-4 text-center'>
                <h1 className='font-heading text-4xl font-semibold tracking-tight sm:text-5xl'>Reclaim</h1>
                <p className='text-lg text-muted-foreground'>Lost and Found Management System</p>
                <p className='text-sm text-muted-foreground'>CST8319 Software Development Project - Group 8</p>
                <div className='mt-2 flex gap-2'>
                    {isAuthenticated ? (
                        <Link to='/found-items' className={buttonVariants({ size: 'lg' })}>
                            Open Reclaim
                        </Link>
                    ) : (
                        <Link to='/login' className={buttonVariants({ size: 'lg' })}>
                            Staff log in
                        </Link>
                    )}
                    <Link to='/about' className={cn(buttonVariants({ variant: 'outline', size: 'lg' }))}>
                        About
                    </Link>
                </div>
            </section>

            <div className='mt-16 overflow-hidden rounded-xl border shadow-md'>
                <img src={foundItemsLight} alt='The Found items page in Reclaim' className='dark:hidden' />
                <img src={foundItemsDark} alt='The Found items page in Reclaim' className='hidden dark:block' />
            </div>

            <section className='mt-16'>
                <h2 className='font-heading text-2xl font-semibold tracking-tight'>What staff can do</h2>
                <ul className='mt-6 grid gap-6 md:grid-cols-2'>
                    {features.map((feature) => (
                        <li key={feature.title}>
                            <h3 className='font-medium'>{feature.title}</h3>
                            <p className='mt-1 text-muted-foreground'>{feature.description}</p>
                        </li>
                    ))}
                </ul>
            </section>
        </>
    );
};

export const Route = createFileRoute('/_public/')({
    component: Index,
});
