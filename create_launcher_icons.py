#!/usr/bin/env python3
"""
Script to generate Android launcher icons in all required sizes
"""
from PIL import Image
import os

# Define the required icon sizes for Android
ICON_SIZES = {
    'mipmap-mdpi': 48,
    'mipmap-hdpi': 72,
    'mipmap-xhdpi': 96,
    'mipmap-xxhdpi': 144,
    'mipmap-xxxhdpi': 192,
}

def create_launcher_icons(source_image_path, output_base_path):
    """
    Create launcher icons in all required sizes
    
    Args:
        source_image_path: Path to the source image (should be high resolution)
        output_base_path: Base path to the res directory
    """
    try:
        # Open the source image
        source_img = Image.open(source_image_path)
        print(f"Source image size: {source_img.size}")
        
        # Convert to RGBA if not already
        if source_img.mode != 'RGBA':
            source_img = source_img.convert('RGBA')
        
        # Create icons for each density
        for density, size in ICON_SIZES.items():
            # Create output directory if it doesn't exist
            output_dir = os.path.join(output_base_path, density)
            os.makedirs(output_dir, exist_ok=True)
            
            # Resize image
            resized_img = source_img.resize((size, size), Image.Resampling.LANCZOS)
            
            # Save ic_launcher.png
            launcher_path = os.path.join(output_dir, 'ic_launcher.png')
            resized_img.save(launcher_path, 'PNG', quality=95)
            print(f"Created {launcher_path} ({size}x{size})")
            
            # Save ic_launcher_round.png (same image)
            launcher_round_path = os.path.join(output_dir, 'ic_launcher_round.png')
            resized_img.save(launcher_round_path, 'PNG', quality=95)
            print(f"Created {launcher_round_path} ({size}x{size})")
        
        print("\nAll launcher icons created successfully!")
        
    except Exception as e:
        print(f"Error creating launcher icons: {e}")
        raise

if __name__ == '__main__':
    # Paths
    script_dir = os.path.dirname(os.path.abspath(__file__))
    source_image = os.path.join(script_dir, 'icons', 'image-removebg-preview.png')
    res_dir = os.path.join(script_dir, 'app', 'src', 'main', 'res')
    
    print("Creating Android launcher icons...")
    print(f"Source: {source_image}")
    print(f"Output: {res_dir}\n")
    
    create_launcher_icons(source_image, res_dir)
