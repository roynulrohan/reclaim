import { createFileRoute } from '@tanstack/react-router';

const About = () => {
    return (
        <section className='my-auto flex flex-col items-center gap-4 text-center'>
            <h1 className='font-heading text-4xl font-semibold tracking-tight'>About</h1>
            <p className='max-w-md text-lg text-muted-foreground'>
                Reclaim is an internal lost and found system for organizations like schools, hotels and businesses. Staff log found items and inquiries about
                lost items, search for possible matches and, soon, record returns.
            </p>
        </section>
    );
};

export const Route = createFileRoute('/_public/about')({
    component: About,
});
