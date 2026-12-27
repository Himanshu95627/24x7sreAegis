import {
  Armchair, Backpack, BatteryCharging, Coffee, Footprints, HardDrive, Headphones, Keyboard, LampDesk,
  Laptop, Lightbulb, Milk, Monitor, Mouse, Package, Speaker, Usb, Watch, Webcam, Wind, Zap,
  type LucideIcon,
} from 'lucide-react';

export const GROUPS = ['Desk', 'Sound', 'Power', 'Home', 'On the go'] as const;
export type Group = (typeof GROUPS)[number];

interface Look {
  icon: LucideIcon;
  hue: number;
  group: Group | null;
}

/** The catalog has no images or categories yet, so both are derived from the name. */
const LOOKS: [prefix: string, icon: LucideIcon, hue: number, group: Group][] = [
  ['Wireless Mouse', Mouse, 25, 'Desk'],
  ['Mechanical Keyboard', Keyboard, 285, 'Desk'],
  ['USB-C Hub', Usb, 230, 'Desk'],
  ['Laptop Stand', Laptop, 85, 'Desk'],
  ['Bluetooth Headphones', Headphones, 340, 'Sound'],
  ['Webcam', Webcam, 195, 'Desk'],
  ['Gaming Monitor', Monitor, 260, 'Desk'],
  ['External SSD', HardDrive, 55, 'Desk'],
  ['Portable Speaker', Speaker, 40, 'Sound'],
  ['Power Bank', BatteryCharging, 145, 'Power'],
  ['Smart Watch', Watch, 310, 'On the go'],
  ['Wireless Charger', Zap, 100, 'Power'],
  ['Desk Lamp', LampDesk, 75, 'Desk'],
  ['Office Chair', Armchair, 170, 'Desk'],
  ['Backpack', Backpack, 15, 'On the go'],
  ['Running Shoes', Footprints, 215, 'On the go'],
  ['Water Bottle', Milk, 240, 'On the go'],
  ['Coffee Maker', Coffee, 50, 'Home'],
  ['Air Purifier', Wind, 185, 'Home'],
  ['Smart Bulb', Lightbulb, 95, 'Home'],
];

export function lookOf(name: string): Look {
  const match = LOOKS.find(([prefix]) => name.startsWith(prefix));
  return match ? { icon: match[1], hue: match[2], group: match[3] } : { icon: Package, hue: 160, group: null };
}

export const money = (amount: number, currency: string) =>
  new Intl.NumberFormat('en-IN', { style: 'currency', currency }).format(amount);

export const when = (iso: string) =>
  new Date(iso).toLocaleString('en-IN', { day: 'numeric', month: 'short', hour: 'numeric', minute: '2-digit' });

export const shortId = (id: string) => id.slice(0, 8).toUpperCase();
