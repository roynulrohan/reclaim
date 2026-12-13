import type { FormEvent } from 'react';
import { useNavigate } from '@tanstack/react-router';
import { SearchIcon } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Field, FieldLabel } from '@/components/ui/field';
import { Input } from '@/components/ui/input';
import { Select, SelectContent, SelectGroup, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import type { Category, ItemStatus, Location } from '@/lib/api';

export interface FoundItemSearchFilters {
    description?: string;
    categoryId?: number;
    locationId?: number;
    status?: ItemStatus;
    dateFrom?: string;
    dateTo?: string;
}

interface SelectOption {
    label: string;
    value: string | null;
}

const statuses: SelectOption[] = [
    { label: 'Any status', value: null },
    { label: 'In storage', value: 'IN_STORAGE' },
    { label: 'Returned', value: 'RETURNED' },
];

interface FoundItemFiltersProps {
    filters: FoundItemSearchFilters;
    categories: Category[];
    locations: Location[];
    onClear: () => void;
    onSearch: () => void;
    autoFocus: boolean;
}

interface FilterSelectProps {
    name: string;
    label: string;
    items: SelectOption[];
    defaultValue?: number | string;
}

function FilterSelect({ name, label, items, defaultValue }: FilterSelectProps) {
    return (
        <Field>
            <FieldLabel htmlFor={`filter-${name}`}>{label}</FieldLabel>
            <Select name={name} items={items} defaultValue={defaultValue ? String(defaultValue) : null}>
                <SelectTrigger id={`filter-${name}`} className='w-full'>
                    <SelectValue />
                </SelectTrigger>
                <SelectContent>
                    <SelectGroup>
                        {items.map((item) => (
                            <SelectItem key={item.label} value={item.value}>
                                {item.label}
                            </SelectItem>
                        ))}
                    </SelectGroup>
                </SelectContent>
            </Select>
        </Field>
    );
}

export function FoundItemFilters({ filters, categories, locations, onClear, onSearch, autoFocus }: FoundItemFiltersProps) {
    const navigate = useNavigate({ from: '/found-items' });

    const categoryItems = [{ label: 'All categories', value: null }, ...categories.map((category) => ({ label: category.name, value: String(category.id) }))];
    const locationItems = [{ label: 'All locations', value: null }, ...locations.map((location) => ({ label: location.name, value: String(location.id) }))];

    const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const form = new FormData(event.currentTarget);
        onSearch();
        navigate({
            search: {
                description: String(form.get('description')).trim() || undefined,
                categoryId: Number(form.get('categoryId')) || undefined,
                locationId: Number(form.get('locationId')) || undefined,
                status: (form.get('status') as ItemStatus) || undefined,
                dateFrom: String(form.get('dateFrom')) || undefined,
                dateTo: String(form.get('dateTo')) || undefined,
            },
        });
    };

    return (
        <form onSubmit={handleSubmit} className='grid gap-4 rounded-lg border p-4 sm:grid-cols-2 lg:grid-cols-3'>
            <Field>
                <FieldLabel htmlFor='filter-description'>Description</FieldLabel>
                <Input id='filter-description' name='description' defaultValue={filters.description} placeholder='e.g. wallet' autoFocus={autoFocus} />
            </Field>
            <FilterSelect name='categoryId' label='Category' items={categoryItems} defaultValue={filters.categoryId} />
            <FilterSelect name='locationId' label='Found at' items={locationItems} defaultValue={filters.locationId} />
            <FilterSelect name='status' label='Status' items={statuses} defaultValue={filters.status} />
            <Field>
                <FieldLabel htmlFor='filter-dateFrom'>Found from</FieldLabel>
                <Input id='filter-dateFrom' name='dateFrom' type='date' defaultValue={filters.dateFrom} />
            </Field>
            <Field>
                <FieldLabel htmlFor='filter-dateTo'>Found to</FieldLabel>
                <Input id='filter-dateTo' name='dateTo' type='date' defaultValue={filters.dateTo} />
            </Field>
            <div className='flex justify-end gap-2 sm:col-span-2 lg:col-span-3'>
                <Button type='button' variant='outline' onClick={onClear}>
                    Clear
                </Button>
                <Button type='submit'>
                    <SearchIcon />
                    Search
                </Button>
            </div>
        </form>
    );
}
