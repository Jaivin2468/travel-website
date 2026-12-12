export const inr = (n) => '₹' + Number(n).toLocaleString('en-IN')

export const label = (s) => s.charAt(0) + s.slice(1).toLowerCase().replaceAll('_', ' ')

export const monthNames = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']